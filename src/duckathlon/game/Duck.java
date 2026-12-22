package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Duck {

    // あひるの大きさ
    private static final int WIDTH = 74;
    private static final int HEIGHT = 54;

    // 移動に関する設定
    private static final double MOVE_SPEED = 4.5;
    private static final double JUMP_POWER = -13.0;
    private static final double GRAVITY = 0.65;

    // あひるの状態
    private double x;
    private double y;
    private double velocityY;

    private boolean onGround;
    private boolean facingRight = true;

    // HPとスタミナ
    private int hp = 100;
    private double stamina = 100;

    // コンストラクタ
    public Duck(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // あひるの状態を更新する
    public void update(boolean left, boolean right,
                       boolean jump, int groundY, int courseWidth) {

        // 左右移動
        if (left && !right) {
            x -= MOVE_SPEED;
            facingRight = false;
        }

        if (right && !left) {
            x += MOVE_SPEED;
            facingRight = true;
        }

        // コースの外に出ないようにする。
        if (x < 0) {
            x = 0;
        }

        if (x + WIDTH > courseWidth) {
            x = courseWidth - WIDTH;
        }

        // ジャンプ
        if (jump && onGround) {
            velocityY = JUMP_POWER;
            onGround = false;
        }

        // 重力と落下
        if (!onGround) {
            velocityY += GRAVITY;
            y += velocityY;
        }

        // 地面との衝突判定
        if (y + HEIGHT >= groundY) {
            y = groundY - HEIGHT;
            velocityY = 0;
            onGround = true;
        }
    }

    // あひるを描画する
    public void draw(Graphics2D g2) {

        Graphics2D g = (Graphics2D) g2.create();

        // 左向きの場合は左右反転する
        if (!facingRight) {
            g.translate(2 * x + WIDTH, 0);
            g.scale(-1, 1);
        }

        // 体
        g.setColor(new Color(255, 215, 65));
        g.fillOval((int)x, (int)y + 10, 52, 36);

        // 頭
        g.fillOval((int)x + 34, (int)y, 32, 31);

        // 羽
        g.setColor(new Color(245, 190, 45));
        g.fillOval((int)x + 17, (int)y + 21, 25, 18);

        // くちばし
        g.setColor(new Color(241, 139, 0));

        int[] px = {
            (int)x + 62,
            (int)x + 74,
            (int)x + 62
        };

        int[] py = {
            (int)y + 11,
            (int)y + 19,
            (int)y + 24
        };

        g.fillPolygon(new Polygon(px, py, 3));

        // 目
        g.setColor(Color.BLACK);
        g.fillOval((int)x + 53, (int)y + 8, 5, 5);

        // 足
        g.setColor(new Color(241, 139, 0));
        g.drawLine((int)x + 25, (int)y + 44,
                   (int)x + 22, (int)y + 53);

        g.drawLine((int)x + 42, (int)y + 44,
                   (int)x + 39, (int)y + 53);

        g.dispose();
    }

    // HPを取得する
    public int getHp() {
        return hp;
    }

    // スタミナを取得する
    public double getStamina() {
        return stamina;
    }

    //あひるのx座標を取得する
    public double getX() {
        return x;
    }
}
