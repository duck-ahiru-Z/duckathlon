package duckathlon.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import duckathlon.common.GameConstants;

public class ClientHandler extends Thread {

    private Socket socket;
    private int playerId;
    private GameServer server;

    private BufferedReader in;
    private PrintWriter out;

    // 通信の初期設定
    public ClientHandler(Socket socket, int playerId, GameServer server) throws IOException {

        this.socket = socket;
        this.playerId = playerId;
        this.server = server;

        in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        out = new PrintWriter(
            socket.getOutputStream(), true
        );
    }

    // クライアントからのメッセージを受信する
    @Override
    public void run() {

        try {

            String message;

            while ((message = in.readLine()) != null) {

                receive(message);
            }

        } catch (IOException e) {

            System.out.println(
                "プレイヤー" + playerId + "との通信が切れました"
            );

        } finally {

            server.removePlayer(playerId);

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("ソケットの終了に失敗しました");
            }
        }
    }

    // 受信したメッセージを処理する
// クライアントから受信したメッセージを処理する
private void receive(String message) {

    if (message.equals("READY")) {
        server.ready(playerId);
        return;
    }

    // MOVE命令の形式を確認する
    if (!message.matches("MOVE [0-9]{1,4} -?[0-9]{1,4}")) {
        return;
    }

    String[] data = message.split(" ");

    int x = Integer.parseInt(data[1]);
    int y = Integer.parseInt(data[2]);

    // 座標の範囲を確認する
    if (x > GameConstants.COURSE_WIDTH
            || y < -200 || y > 1000) {
        return;
    }

    server.broadcast(
        "MOVE " + playerId + " " + x + " " + y
    );
}

    // クライアントにメッセージを送信する
    public void send(String message) {

        out.println(message);
    }
}
