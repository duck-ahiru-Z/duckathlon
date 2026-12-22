package duckathlon.server;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    // ポート番号
    private static final int PORT = 50000;

    // 最大接続人数
    private static final int MAX_PLAYERS = 5;

    // 接続中のプレイヤーを管理する
    private ClientHandler[] players =
        new ClientHandler[MAX_PLAYERS];

    public static void main(String[] args) {

        GameServer server = new GameServer();
        server.start();
    }

    // サーバーを起動する
    public void start() {

        try (ServerSocket serverSocket =
                 new ServerSocket(PORT)) {

            System.out.println("サーバーを起動しました");

            while (true) {

                // クライアントからの接続を待つ
                Socket socket = serverSocket.accept();

                try {
                    addPlayer(socket);
                } catch (IOException e) {
                    socket.close();
                }
            }

        } catch (IOException e) {
            System.out.println("サーバーエラー: " + e.getMessage());
        }
    }

    // プレイヤーを登録する
    private synchronized void addPlayer(Socket socket)
            throws IOException {

        for (int i = 0; i < players.length; i++) {

            if (players[i] == null) {

                int playerId = i + 1;

                ClientHandler player =
                    new ClientHandler(socket, playerId, this);

                players[i] = player;

                // プレイヤー番号を通知する
                player.send("WELCOME " + playerId);

                // 参加中のプレイヤーを相互に通知する
                for (int j = 0; j < players.length; j++) {

                    if (players[j] != null && j != i) {

                        player.send("JOIN " + (j + 1));

                        players[j].send("JOIN " + playerId);
                    }
                }

                player.start();

                System.out.println(
                    "プレイヤー" + playerId + "が参加しました"
                );

                return;
            }
        }

        // 満員の場合
        PrintWriter out =
            new PrintWriter(socket.getOutputStream(), true);

        out.println("FULL");
        socket.close();
    }

    // プレイヤーの接続が切れた場合
    public synchronized void removePlayer(int playerId) {

        players[playerId - 1] = null;

        broadcast("LEAVE " + playerId);

        System.out.println(
            "プレイヤー" + playerId + "が退出しました"
        );
    }

    // 接続中の全員にメッセージを送信する
    public synchronized void broadcast(String message) {

        for (int i = 0; i < players.length; i++) {

            if (players[i] != null) {
                players[i].send(message);
            }
        }
    }
}