package jdbcfirstclass.gpanne.util;

import java.io.BufferedReader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Petit "pont" pour utiliser SQL Server LocalDB depuis Java.
 *
 * LocalDB n'accepte que les connexions par named pipe, et le driver JDBC de Microsoft
 * ne parle que TCP. Ce pont ouvre un port TCP local (127.0.0.1, port choisi au hasard)
 * et recopie les octets dans les deux sens entre le driver et le named pipe de LocalDB.
 * Il est demarre automatiquement par DBConnection : rien a installer.
 */
public final class LocalDbPont {

    private static final Pattern PIPE = Pattern.compile("(\\\\\\\\\\.\\\\pipe\\\\LOCALDB#[0-9A-Fa-f]+\\\\tsql\\\\query)");

    private LocalDbPont() {}

    /** Demarre l'instance LocalDB, lance le pont et retourne le port TCP a utiliser. */
    public static int demarrer(String instance) throws IOException {
        String pipe = trouverPipe(instance);
        ServerSocket serveur = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        Thread accepteur = new Thread(() -> {
            while (true) {
                try {
                    Socket client = serveur.accept();
                    relier(client, pipe);
                } catch (IOException e) {
                    return;
                }
            }
        }, "localdb-pont");
        accepteur.setDaemon(true);
        accepteur.start();
        return serveur.getLocalPort();
    }

    /** Le nom du pipe change a chaque demarrage de LocalDB : on le demande a "sqllocaldb info". */
    private static String trouverPipe(String instance) throws IOException {
        executer("sqllocaldb", "start", instance);
        String info = executer("sqllocaldb", "info", instance);
        Matcher m = PIPE.matcher(info);
        if (m.find()) return m.group(1);

        // Secours : si sqllocaldb ne repond pas, on cherche directement le pipe LocalDB ouvert
        List<String> trouves = new ArrayList<>();
        try (DirectoryStream<Path> pipes = Files.newDirectoryStream(Paths.get("\\\\.\\pipe\\"))) {
            for (Path p : pipes) {
                if (PIPE.matcher(p.toString()).matches()) trouves.add(p.toString());
            }
        }
        if (trouves.size() == 1) return trouves.get(0);
        throw new IOException("Named pipe de LocalDB introuvable. Ouvre l'instance dans SSMS puis reessaie."
                + " Sortie de sqllocaldb :\n" + info);
    }

    /** Recopie client -> pipe et pipe -> client dans deux threads. */
    private static void relier(Socket client, String pipe) throws IOException {
        // AsynchronousFileChannel ouvre le pipe en mode "overlapped" : lecture et ecriture simultanees possibles
        AsynchronousFileChannel canal = AsynchronousFileChannel.open(Paths.get(pipe),
                StandardOpenOption.READ, StandardOpenOption.WRITE);
        InputStream depuisClient = client.getInputStream();
        OutputStream versClient = client.getOutputStream();

        Thread versPipe = new Thread(() -> {
            byte[] tampon = new byte[32 * 1024];
            try {
                int n;
                while ((n = depuisClient.read(tampon)) != -1) {
                    ByteBuffer buf = ByteBuffer.wrap(tampon, 0, n);
                    while (buf.hasRemaining()) canal.write(buf, 0).get();
                }
            } catch (IOException | InterruptedException | ExecutionException ignored) {
            } finally {
                fermer(client, canal);
            }
        }, "localdb-pont-envoi");

        Thread versSocket = new Thread(() -> {
            ByteBuffer buf = ByteBuffer.allocate(32 * 1024);
            try {
                while (true) {
                    buf.clear();
                    int n = canal.read(buf, 0).get();
                    if (n < 0) break;
                    versClient.write(buf.array(), 0, n);
                    versClient.flush();
                }
            } catch (IOException | InterruptedException | ExecutionException ignored) {
            } finally {
                fermer(client, canal);
            }
        }, "localdb-pont-reception");

        versPipe.setDaemon(true);
        versSocket.setDaemon(true);
        versPipe.start();
        versSocket.start();
    }

    private static void fermer(Socket client, AsynchronousFileChannel canal) {
        try { client.close(); } catch (IOException ignored) { }
        try { canal.close(); } catch (IOException ignored) { }
    }

    private static String executer(String... cmd) throws IOException {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String ligne;
            while ((ligne = r.readLine()) != null) out.append(ligne).append('\n');
        }
        try { p.waitFor(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return out.toString();
    }
}
