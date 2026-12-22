package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Duck {

    // あひるの大きさ
    private static final int WIDTH = 74;
    private static final int HEIGHT = 54;

    // 水上移動に関する設定
    private static final double SWIM_SPEED = 3.0;
    private static final int WATER_DEPTH = 15;

    // 落下後の復活までの待ち時間
    private static final int RESPAWN_TIME = 60;

    // 移動に関する設定
    private static final double MOVE_SPEED = 4.5;
    private static final double JUMP_POWER = -13.0;
    private static final double GRAVITY = 0.65;

    // 水上にいるか
    private boolean swimming;

    // 復活までの残り時間
    private int respawnTimer;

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
                    boolean jump, int groundY,
                    Course course, int screenHeight) {

        // 復活待ちの間は操作できない
        if (respawnTimer > 0) {
            respawnTimer--;

            if (respawnTimer == 0) {
                respawn(course.getRespawnX(), groundY);
            }

            return;
        }

        // 地形に応じて移動速度を変更する
        double speed = MOVE_SPEED;

        if (swimming) {
            speed = SWIM_SPEED;
        }

        // 左右移動
        if (left && !right) {
            x -= speed;
            facingRight = false;
        }

        if (right && !left) {
            x += speed;
            facingRight = true;
        }

        // コース外に出ないようにする
        if (x < 0) {
            x = 0;
        }

        if (x + WIDTH > course.getWidth()) {
            x = course.getWidth() - WIDTH;
        }

        // あひるの中心位置で地形を判定する
        double centerX = x + WIDTH / 2.0;

        boolean water = course.isWater(centerX);
        boolean hole = course.isHole(centerX);

        // ジャンプ
        if (jump && onGround) {
            velocityY = JUMP_POWER;
            onGround = false;
            swimming = false;
        }

        // 重力
        velocityY += GRAVITY;
        y += velocityY;

        onGround = false;
        swimming = false;

        // 穴以外の場所には足場がある
        if (!hole) {

            int floorY = groundY;

            // 水上では体の一部を水に沈める
            if (water) {
                floorY += WATER_DEPTH;
            }

            if (y + HEIGHT >= floorY && velocityY >= 0) {
                y = floorY - HEIGHT;
                velocityY = 0;
                onGround = true;
                swimming = water;
            }
        }

        // 画面下に落下した場合
        if (y > screenHeight) {
            respawnTimer = RESPAWN_TIME;
        }
    }

    // 指定した地点に復活する
    private void respawn(int startX, int groundY) {

        x = startX;
        y = groundY - HEIGHT;

        velocityY = 0;

        onGround = true;
        swimming = false;
    }


    // あひるを描画する
    public void draw(Graphics2D g2) {

        Graphics2D g = (Graphics2D) g2.create();

        //復活の待ち時間の間は描画しない
        if (respawnTimer > 0) {
            return;
        }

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

    //水上にいるかどうかを取得する
    public boolean isSwimming() {
        return swimming;
    }

    //復活待ちか取得する
    public boolean isRespawning() {
        return respawnTimer > 0;
    }
}
