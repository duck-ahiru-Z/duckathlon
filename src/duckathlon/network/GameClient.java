package duckathlon.network;

import java.io.*;
import java.net.Socket;

public class GameClient extends Thread {

    // プレイヤーの接続状態を管理する（1～5を使用）
    private final boolean[] players = new boolean[6];

    // 自分のプレイヤー番号
    private int myId;

    // ゲーム画面に表示する接続状況
    private volatile String status = "接続中";

    public String getStatus() {
        return status;
    }

    // サーバーに接続する
    @Override
    public void run() {

        try (Socket socket = new Socket("127.0.0.1", 50000);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {

            String line;

            // サーバーからの受信待ち
            while ((line = in.readLine()) != null) {

                // 満員の場合
                if (line.equals("FULL")) {
                    status = "満員です";
                    return;
                }

                receive(line);
            }

            status = "サーバーとの接続が切れました";

        } catch (IOException e) {

            status = myId == 0 ? "接続できません" : "通信が切れました";
        }
    }

    // サーバーから受信したメッセージを処理する
    private void receive(String line) {

        String[] data = line.split(" ");

        // メッセージの形式とプレイヤー番号を確認する
        if (data.length != 2 || !data[1].matches("[1-5]")) {
            return;
        }

        int id = Integer.parseInt(data[1]);

        switch (data[0]) {

            case "WELCOME":
                myId = id;
                players[id] = true;
                break;

            case "JOIN":
                players[id] = true;
                break;

            case "LEAVE":
                players[id] = false;
                break;

            default:
                return;
        }

        // 接続中のプレイヤー一覧を作成する
        String list = "";

        for (int i = 1; i <= 5; i++) {

            if (players[i]) {
                list += " " + i + "P";
            }
        }

        status = "自分 " + myId + "P    参加中" + list;
    }
}