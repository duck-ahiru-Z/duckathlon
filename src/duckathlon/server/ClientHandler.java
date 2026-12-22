package duckathlon.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {

    private Socket socket;
    private int playerId;
    private GameServer server;

    private BufferedReader in;
    private PrintWriter out;

    // 通信の初期設定
    public ClientHandler(Socket socket,
                         int playerId,
                         GameServer server)
                         throws IOException {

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
    private void receive(String message) {

        // 今後、移動情報などの処理を追加する
    }

    // クライアントにメッセージを送信する
    public void send(String message) {

        out.println(message);
    }
}