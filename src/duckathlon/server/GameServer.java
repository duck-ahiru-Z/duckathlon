package duckathlon.server;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import duckathlon.common.GameConstants;


public class GameServer {

    // 接続中のプレイヤーを管理する
    private ClientHandler[] players =
        new ClientHandler[GameConstants.MAX_PLAYERS];

    private final GameRoom room = new GameRoom();

    private Thread countdown;

    public static void main(String[] args) {

        GameServer server = new GameServer();
        server.start();
    }

    // サーバーを起動する
    public void start() {

        try (ServerSocket serverSocket =
                 new ServerSocket(GameConstants.PORT)) {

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

        // カウントダウン開始後は参加できない
        if (room.running || countdown != null) {

            PrintWriter out =
                new PrintWriter(socket.getOutputStream(), true);

            out.println("BUSY");

            socket.close();

            return;
        }
        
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


                // 既に準備が完了している参加者を通知する
                for (int id = 1; id < room.ready.length; id++) {

                    if (room.ready[id]) {
                        player.send("READY " + id);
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
        room.ready[playerId] = false;

        broadcast("LEAVE " + playerId);

        checkEnd();

        checkStart();

        System.out.println(
            "プレイヤー" + playerId + "が退出しました"
        );

        // 全員が退出したら次のレースに備える
        for (ClientHandler player : players) {

            if (player != null) {
                return;
            }
        }

        room.running = false;
    }
    
    // 接続中の全員にメッセージを送信する
    public synchronized void broadcast(String message) {

        for (int i = 0; i < players.length; i++) {

            if (players[i] != null) {
                players[i].send(message);
            }
        }
    }

    
    // プレイヤーを準備完了にする
    public synchronized void ready(int id) {

        if (room.running || room.ready[id]) {
            return;
        }

        room.ready[id] = true;

        broadcast("READY " + id);

        checkStart();
    }


    // レース中のみ移動情報を送信する
    public synchronized void move(int id, int x, int y) {

        if (!room.running || room.finished(id)) {
            return;
        }

        broadcast(
            "MOVE " + id + " " + x + " " + y
        );

        if (x >= GameConstants.GOAL_X) {

            int rank = room.finish(id);

            broadcast(
                "FINISH " + id + " " + rank
                + " " + room.elapsedMillis()
            );

            checkEnd();
        }
    }

    // レースの開始条件を確認する
    private void checkStart() {

        if (room.running) {
            return;
        }

        if (!room.canStart(players)) {

            if (countdown != null) {

                countdown.interrupt();
                countdown = null;

                broadcast("WAIT");
            }

            return;
        }

        if (countdown == null) {

            countdown = new Thread(new Runnable() {

                @Override
                public void run() {

                    try {

                        for (int i = 3; i >= 0; i--) {

                            if (!tick(i)) {
                                return;
                            }

                            if (i > 0) {
                                Thread.sleep(1000);
                            }
                        }

                    } catch (InterruptedException e) {
                        return;
                    }
                }
            });

            countdown.start();
        }
    }



    private synchronized boolean tick(int seconds) {

        // 中止されたカウントダウンは処理しない
        if (Thread.currentThread() != countdown) {
            return false;
        }

        if (seconds > 0) {

            broadcast("COUNT " + seconds);

        } else {

            room.startRace();
            countdown = null;

            broadcast("START");
        }

        return true;
    }


    // 参加者全員がゴールしたか確認する
    private void checkEnd() {

        if (!room.running || room.ended) {
            return;
        }

        for (int i = 0; i < players.length; i++) {

            if (players[i] != null
                    && !room.finished(i + 1)) {

                return;
            }
        }

        room.ended = true;

        broadcast("END");
    }
}