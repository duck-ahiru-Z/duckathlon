
package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;

public class GameWorld {

    private Duck duck;//あひるを管理

    private int groundY;

    // ゲームの初期設定
    public GameWorld() {
        duck = new Duck(120, 400);//あひるの初期位置を設定
    }

    // ゲームの状態を更新する
    public void update(boolean left, boolean right,
                       boolean jump, int width, int height) {

        // 地面の位置を決める
        groundY = height - 85;

        // あひるの状態を更新する
        duck.update(left, right, jump, groundY, width);
    }

    // ゲーム画面を描画する
    public void draw(Graphics2D g2, int width, int height) {

        // 空
        g2.setColor(new Color(190, 225, 245));
        g2.fillRect(0, 0, width, height);

        // 雲
        g2.setColor(Color.WHITE);
        g2.fillOval(100, 70, 100, 35);
        g2.fillOval(130, 55, 70, 45);
        g2.fillOval(650, 100, 120, 40);
        g2.fillOval(680, 80, 75, 50);

        // 地面
        g2.setColor(new Color(125, 175, 75));
        g2.fillRect(0, groundY, width, height - groundY);

        // 地面の上の草
        g2.setColor(new Color(75, 145, 55));
        g2.fillRect(0, groundY, width, 12);

        // あひるを描画
        duck.draw(g2);

        // 操作説明
        g2.setColor(Color.BLACK);
        g2.drawString("A / D : Move", 20, 30);
        g2.drawString("W / SPACE : Jump", 20, 50);
    }
}
