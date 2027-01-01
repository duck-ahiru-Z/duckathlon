package duckathlon.server;

import duckathlon.common.GameConstants;

public class GameRoom {



    // プレイヤーごとの準備状態
    final boolean[] ready =
        new boolean[GameConstants.MAX_PLAYERS + 1];

    boolean running;

    // 各プレイヤーの着順
    private final int[] ranks = new int[GameConstants.MAX_PLAYERS + 1];

    // ゴールした人数
    private int finishCount;

    // レースの開始時刻
    private long startTime;


    boolean ended;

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

    //ゴール済みかどうかを確認
    public boolean finished(int id) {

        return ranks[id] != 0;
    }


    // ゴールした順に順位を決定する
    public int finish(int id) {

        finishCount++;

        ranks[id] = finishCount;

        return finishCount;
    }

    //レース開始時の初期化
    public void startRace() {

        java.util.Arrays.fill(ranks, 0);

        finishCount = 0;

        running = true;

        startTime = System.nanoTime();

        ended = false;

    }

    // レース開始からの経過時間をミリ秒で返す
    public long elapsedMillis() {

        return (System.nanoTime() - startTime)
            / 1_000_000;
    }

    // レースを終了して次の準備を受け付ける
    public void endRace() {

        running = false;
        ended = true;

        java.util.Arrays.fill(ready, false);
    }
}