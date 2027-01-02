package duckathlon.network;

import java.io.*;
import java.net.Socket;
import javax.swing.SwingUtilities;
import duckathlon.game.GameWorld;
import duckathlon.common.GameConstants;

public class GameClient extends Thread {

    // プレイヤーの接続状態
    private final boolean[] players = new boolean[GameConstants.MAX_PLAYERS + 1];

    // 各プレイヤーの準備状態
    private final boolean[] ready =
        new boolean[players.length];

    private volatile boolean requested;
    private volatile boolean canReady;
    private volatile boolean running;

    private volatile String guide = "";

    private int myId;

    private final GameWorld world;

    // 最新の移動情報
    private volatile String latestMove;

    // 接続状況
    private volatile String status = "接続中";

    // ゴールしたプレイヤーの順位とタイム
    private volatile String results = "";

    // クライアント側の表示用開始時刻
    private volatile long startTime;

    public GameClient(GameWorld world) {
        this.world = world;
    }

    public String getStatus() {
        return status;
    }

    // 最新の座標を保存する
    public void setMove(String move) {
        latestMove = move;
    }


    // 一定間隔で位置情報を送信する
    private void sendLoop(Socket socket) {

        try {

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );



            while (!socket.isClosed()) {

                if (requested) {
                    out.println("READY");
                    requested = false;
                }

                String move = latestMove;

                if (running && move != null) {

                    out.println(move);

                    if (out.checkError()) {
                        return;
                    }
                }

                // 50ミリ秒ごとに送信する
                Thread.sleep(50);
            }

        } catch (IOException | InterruptedException e) {
            return;
        }
    }

    // サーバーとの通信
    @Override
    public void run() {

        try (Socket socket = new Socket("127.0.0.1", GameConstants.PORT);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {

            String line;

            while ((line = in.readLine()) != null) {

                if (line.equals("BUSY")) {

                    status = "開始済みのため参加できません";

                    return;
                }

                if (line.equals("FULL")) {
                    status = "満員です";
                    return;
                }

                // 接続が受理されたら送信を開始する
                if (line.startsWith("WELCOME ")
                        && validId(line.substring(8))
                        && myId == 0) {

                    new Thread(new Runnable() {

                        @Override
                        public void run() {
                            sendLoop(socket);
                        }

                    }).start();
                }

                receive(line);
            }

            status = "サーバーとの接続が切れました";

        } catch (IOException e) {

            status = myId == 0
                ? "接続できません"
                : "通信が切れました";

        } finally {
            running = false;
            guide = "";

            // 切断後は他のプレイヤーを画面から削除する
            SwingUtilities.invokeLater(new Runnable() {

                @Override
                public void run() {

                    for (int i = 1; i < players.length; i++) {
                        world.removeOther(i);
                    }
                }
            });
        }
    }

    // プレイヤー番号が正しいか確認する
    private boolean validId(String value) {

        if (!value.matches("[1-9][0-9]{0,8}")) {
            return false;
        }

        int id = Integer.parseInt(value);

        return id <= GameConstants.MAX_PLAYERS;
    }

    // サーバーから受信したメッセージを処理する
    private void receive(String line) {

        String[] data = line.split(" ");

        // カウントダウン
        if (line.matches("COUNT [1-3]")) {

            if (data[1].equals("3")) {

                results = "";

                SwingUtilities.invokeLater(new Runnable() {

                    @Override
                    public void run() {

                        world.resetRace();

                        latestMove = null;
                    }
                });
            }

            guide = data[1];

            return;
        }

        // 待機状態に戻る
        if (line.equals("WAIT")) {

            guide = "参加者を待っています";

            return;
        }

        // レース開始
        if (line.equals("START")) {

            guide = "";

            java.util.Arrays.fill(ready, false);

            startTime = System.nanoTime();

            running = true;

            updateStatus();

            return;
        }

        // 移動情報
        if (line.startsWith("FINISH ")) {

            receiveFinish(data);

            return;
        }

        if (line.equals("END")) {

            running = false;

            java.util.Arrays.fill(ready, false);

            guide = "レース終了　Enterで再戦";

            updateStatus();

            canReady = true;

            return;
        }

        if (line.startsWith("MOVE ")) {
            receiveMove(line, data);
            return;
        }

        // 接続に関する命令の形式を確認する
        if (data.length != 2 || !validId(data[1])) {
            return;
        }

        int id = Integer.parseInt(data[1]);

        switch (data[0]) {

            case "WELCOME":
                myId = id;
                canReady = true;
                guide = "Enterで準備完了";
                players[id] = true;
                break;

            case "JOIN":
                players[id] = true;
                break;

            case "LEAVE":
                ready[id] = false;
                players[id] = false;

                SwingUtilities.invokeLater(new Runnable() {

                    @Override
                    public void run() {
                        world.removeOther(id);
                    }
                });

                break;

            case "READY":
                ready[id] = true;

                if (id == myId) {
                    guide = "他の参加者を待っています";
                }

                break;

            default:
                return;
        }

        updateStatus();
    }

    // 他のプレイヤーの移動情報を処理する
    private void receiveMove(String line, String[] data) {

        if (line.matches("MOVE [0-9]+ [0-9]{1,4} -?[0-9]{1,4}")
                && validId(data[1])) {

            int sender = Integer.parseInt(data[1]);

            // 自分と未参加のプレイヤーは除外する
            if (sender == myId || !players[sender]) {
                return;
            }

            int x = Integer.parseInt(data[2]);
            int y = Integer.parseInt(data[3]);

            SwingUtilities.invokeLater(new Runnable() {

                @Override
                public void run() {
                    world.moveOther(sender, x, y);
                }
            });
        }
    }

    // 接続中のプレイヤー一覧を更新する
    private void updateStatus() {

        String list = "";

        for (int i = 1; i < players.length; i++) {

            if (players[i]) {

                list += " " + i + "P";

                if (ready[i] && !running) {
                    list += "(済)";
                }
            }
        }

        status = "自分 " + myId + "P    参加中" + list;
    }

    public void requestReady() {

        if (canReady) {

            canReady = false;

            requested = true;
        }
    }

    public boolean isRunning() {
        return running;
    }

    public String getGuide() {
        return guide;
    }

    public String getResults() {
        return results;
    }

    //ゴールの処理
    private void receiveFinish(String[] data) {

        if (data.length != 4
                || !validId(data[1])
                || !validId(data[2])
                || !data[3].matches("[0-9]{1,13}")) {

            return;
        }

        int id = Integer.parseInt(data[1]);

        long time = Long.parseLong(data[3]);

        String seconds = String.format(
            java.util.Locale.ROOT,
            "%.2f",
            time / 1000.0
        );

        results += data[2] + "位  "
            + id + "P  "
            + seconds + "秒\n";

        // 自分がゴールした場合
        if (id == myId) {

            running = false;

            guide = "ゴール！ " + data[2] + "位";
        }
    }


    public long getElapsedMillis() {

        return (System.nanoTime() - startTime)
            / 1_000_000;
    }
}