package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Obstacle {

    // 障害物の種類
    public static final int ROCK = 1;
    public static final int SPIKE = 2;

    private int x;
    private int width;
    private int height;
    private int type;
    private int damage;

    // 障害物の初期設定
    public Obstacle(int x, int type) {

        this.x = x;
        this.type = type;

        if (type == ROCK) {
            width = 50;
            height = 40;
            damage = 0;
        }

        if (type == SPIKE) {
            width = 60;
            height = 30;
            damage = 30;
        }
    }

    // 障害物を描画する
    public void draw(Graphics2D g, int groundY) {

        int y = groundY - height;

        // 岩
        if (type == ROCK) {

            g.setColor(new Color(100, 100, 100));
            g.fillRoundRect(x, y, width, height, 18, 18);

            g.setColor(new Color(145, 145, 145));
            g.fillRoundRect(x + 8, y + 6, 22, 10, 8, 8);
        }

        // トゲ
        if (type == SPIKE) {

            g.setColor(new Color(210, 65, 55));

            for (int i = 0; i < 3; i++) {

                int startX = x + i * 20;

                int[] px = {
                    startX,
                    startX + 10,
                    startX + 20
                };

                int[] py = {
                    groundY,
                    y,
                    groundY
                };

                g.fillPolygon(px, py, 3);
            }
        }
    }

    // 当たり判定用の長方形を返す
    public Rectangle getBounds(int groundY) {

        return new Rectangle(
            x,
            groundY - height,
            width,
            height
        );
    }

    // ダメージ量を取得する
    public int getDamage() {
        return damage;
    }

    // 足場として利用できる障害物か判定する
    public boolean isSolid() {
        return type == ROCK;
    }
}