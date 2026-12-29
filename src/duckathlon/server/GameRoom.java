package duckathlon.server;

import duckathlon.common.GameConstants;

public class GameRoom {

    // プレイヤーごとの準備状態
    final boolean[] ready =
        new boolean[GameConstants.MAX_PLAYERS + 1];

    boolean running;

    // レースを開始できるか確認する
    boolean canStart(ClientHandler[] players) {

        int count = 0;

        for (int i = 0; i < players.length; i++) {

            if (players[i] != null) {

                count++;

                if (!ready[i + 1]) {
                    return false;
                }
            }
        }

        return count >= 2;
    }
}