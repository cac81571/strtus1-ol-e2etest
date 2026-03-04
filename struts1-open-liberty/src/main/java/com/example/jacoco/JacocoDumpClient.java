package com.example.jacoco;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * JaCoCo エージェントの tcpserver に接続し、実行データをファイルに保存する。
 * 読み取りタイムアウト（30秒）で、エージェントが接続を閉じない場合もブロックしない。
 * 使用例: mvn exec:java -Dexec.mainClass=com.example.jacoco.JacocoDumpClient -Dexec.args="127.0.0.1 6300 coverage/jacoco.exec"
 */
public class JacocoDumpClient {

    private static final int READ_TIMEOUT_MS = 30000;

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6300;
        String outPath = args.length > 2 ? args[2] : "coverage/jacoco.exec";

        Socket socket = null;
        InputStream in = null;
        OutputStream out = null;
        try {
            socket = new Socket(host, port);
            socket.setSoTimeout(READ_TIMEOUT_MS);
            in = socket.getInputStream();
            out = new FileOutputStream(outPath);
            byte[] buf = new byte[8192];
            int n;
            long total = 0;
            try {
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    total += n;
                }
            } catch (SocketTimeoutException e) {
                // エージェントが接続を閉じない場合、タイムアウト時点までに読んだデータで完了とする
            }
            System.out.println("Dumped " + total + " bytes to " + outPath);
        } finally {
            if (out != null) try { out.close(); } catch (Exception e) { }
            if (in != null) try { in.close(); } catch (Exception e) { }
            if (socket != null) try { socket.close(); } catch (Exception e) { }
        }
    }
}
