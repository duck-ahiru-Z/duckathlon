package duckathlon.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;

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


    // HPに関する設定
    private static final int MAX_HP = 100;
    private static final int INVINCIBLE_TIME = 60;

    // スタート地点
    public static final int START_X = 120;

    // HPとスタミナ
    private int hp = MAX_HP;
    private double stamina = 100;

    // ダメージ後の無敵時間
    private int invincibleTimer;


    // コンストラクタ
    public Duck(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // 通信で受信した座標を反映する
    void setPosition(int x, int y) {

        this.x = x;
        this.y = y;
    }

    // あひるの状態を更新する
    public void update(boolean left, boolean right,
                       boolean jump, int groundY,
                       Course course, int screenHeight) {

        // 復活待ち
        if (respawnTimer > 0) {

            updateRespawn(course, groundY);
            return;
        }

        // 無敵時間の更新
        if (invincibleTimer > 0) {
            invincibleTimer--;
        }

        // 左右移動
        moveHorizontal(left, right, course);

        // 上下移動
        moveVertical(jump, groundY, course);

        // 画面下への落下
        if (y > screenHeight) {
            respawnTimer = RESPAWN_TIME;
        }
    }

    // 左右方向の移動
    private void moveHorizontal(boolean left,
                                boolean right,
                                Course course) {

        double speed = MOVE_SPEED;

        // 水上では移動速度を下げる
        if (swimming) {
            speed = SWIM_SPEED;
        }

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
    }

    // ジャンプと落下、着地処理
    private void moveVertical(boolean jump,
                              int groundY,
                              Course course) {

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

        // 穴以外には足場がある
        if (!hole) {

            int floorY = groundY;

            if (water) {
                floorY += WATER_DEPTH;
            }

            // 着地
            if (y + HEIGHT >= floorY && velocityY >= 0) {

                y = floorY - HEIGHT;
                velocityY = 0;

                onGround = true;
                swimming = water;
            }
        }
    }

    // 復活までの時間と復活地点を管理する
    private void updateRespawn(Course course, int groundY) {

        respawnTimer--;

        if (respawnTimer == 0) {

            if (hp <= 0) {

                // HPが0の場合はスタート地点から復活
                hp = MAX_HP;
                respawn(START_X, groundY);

            } else {

                // 穴に落ちた場合は穴の手前から復活
                respawn(course.getRespawnX(), groundY);
            }

            invincibleTimer = INVINCIBLE_TIME;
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


    // ダメージを受ける
    public void damage(int amount) {

        // 無敵時間中と復活待ちはダメージを受けない
        if (invincibleTimer > 0 || respawnTimer > 0) {
            return;
        }

        hp -= amount;

        // HPが0になった場合
        if (hp <= 0) {

            hp = 0;
            respawnTimer = RESPAWN_TIME;

        } else {

            invincibleTimer = INVINCIBLE_TIME;
        }
    }

    //最大HPを取得するメソッド
    public int getMaxHp() {
        return MAX_HP;
    }

    // あひるの当たり判定
    public Rectangle getBounds() {

        return new Rectangle(
            (int)x + 8,
            (int)y + 5,
            WIDTH - 16,
            HEIGHT - 5
        );
    }



    // あひるを描画する
    public void draw(Graphics2D g2) {

        Graphics2D g = (Graphics2D) g2.create();

        //復活の待ち時間の間は描画しない
        if (respawnTimer > 0) {
            return;
        }

        // 無敵時間中は点滅させる
        if (invincibleTimer > 0 &&
            (invincibleTimer / 5) % 2 == 0) {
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

    // あひるのY座標を取得する
    public double getY() {
        return y;
    }
}
