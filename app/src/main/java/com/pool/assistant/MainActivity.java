package com.pool.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    PoolTable table;
    TextView info;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 18, 12, 12);
        root.setBackgroundColor(Color.rgb(7,16,12));

        TextView title = new TextView(this);
        title.setText("POOL ASSISTANT");
        title.setTextColor(Color.rgb(40,255,120));
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        info.setPadding(5,12,5,12);
        root.addView(info);

        table = new PoolTable();
        root.addView(table, new LinearLayout.LayoutParams(
            -1, 0, 1f));

        Button shoot = new Button(this);
        shoot.setText("SHOOT");
        root.addView(shoot);
        shoot.setOnClickListener(v -> table.shoot());

        Button reset = new Button(this);
        reset.setText("RESET TABLE");
        root.addView(reset);
        reset.setOnClickListener(v -> table.reset());

        setContentView(root);
        table.updateInfo();
    }

    class Ball {
        float x,y,vx,vy;
        int color;
        boolean active = true;
        RuleEngine.BallType type;

        Ball(float x,float y,int color,
             RuleEngine.BallType type) {
            this.x=x;
            this.y=y;
            this.color=color;
            this.type=type;
        }
    }

    class PoolTable extends View {
        Paint p = new Paint(3);
        ArrayList<Ball> balls = new ArrayList<>();
        float aimX, aimY;
        float radius = 13;
        boolean moving = false;
        int remainingOwn = 7;
        String message = "Touch the table to aim";

        PoolTable() {
            super(MainActivity.this);
            reset();
        }

        void reset() {
            balls.clear();
            remainingOwn = 7;
            moving = false;

            balls.add(new Ball(.22f,.50f,Color.WHITE,
                RuleEngine.BallType.CUE_BALL));

            int[] colors = {
                Color.RED, Color.BLUE
            };

            for(int i=0;i<7;i++) {
                balls.add(new Ball(
                    .62f+(i%3)*.045f,
                    .32f+(i/3)*.075f,
                    colors[0],
                    RuleEngine.BallType.OWN_BALL));
            }

            for(int i=0;i<7;i++) {
                balls.add(new Ball(
                    .76f+(i%3)*.035f,
                    .30f+(i/3)*.075f,
                    colors[1],
                    RuleEngine.BallType.OPPONENT_BALL));
            }

            balls.add(new Ball(.88f,.50f,Color.BLACK,
                RuleEngine.BallType.BLACK_8));

            aimX = .50f;
            aimY = .50f;
            message = "Touch table to aim";
            invalidate();
            updateInfo();
        }

        Ball cue() {
            return balls.get(0);
        }

        void shoot() {
            if(moving) return;

            Ball c = cue();
            float dx = aimX*getWidth()-c.x;
            float dy = aimY*getHeight()-c.y;
            float len = (float)Math.sqrt(dx*dx+dy*dy);

            if(len < 10) {
                message = "Choose a direction first";
                updateInfo();
                return;
            }

            float power = Math.min(13f,len/18f);
            c.vx = dx/len*power;
            c.vy = dy/len*power;
            moving = true;
            message = "Simulating shot...";
            updateInfo();
            postInvalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w=getWidth(), h=getHeight();

            radius = Math.max(9,Math.min(w,h)*.035f);

            p.setColor(Color.rgb(105,62,30));
            canvas.drawRect(0,0,w,h,p);

            p.setColor(Color.rgb(12,105,65));
            canvas.drawRect(12,12,w-12,h-12,p);

            float pocket = radius*1.5f;
            p.setColor(Color.BLACK);
            canvas.drawCircle(15,15,pocket,p);
            canvas.drawCircle(w/2,15,pocket,p);
            canvas.drawCircle(w-15,15,pocket,p);
            canvas.drawCircle(15,h-15,pocket,p);
            canvas.drawCircle(w/2,h-15,pocket,p);
            canvas.drawCircle(w-15,h-15,pocket,p);

            Ball c=cue();
            if(!moving) {
                p.setColor(Color.YELLOW);
                p.setStrokeWidth(2);
                canvas.drawLine(c.x,c.y,aimX*w,aimY*h,p);
            }

            for(Ball b:balls) {
                if(!b.active) continue;
                p.setColor(b.color);
                canvas.drawCircle(b.x,b.y,radius,p);
                p.setColor(Color.WHITE);
                p.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(b.x,b.y,radius,p);
                p.setStyle(Paint.Style.FILL);
            }

            if(moving) {
                step();
                postInvalidateDelayed(16);
            }
        }

        void step() {
            float w=getWidth(), h=getHeight();
            boolean any=false;

            for(Ball b:balls) {
                if(!b.active) continue;

                b.x+=b.vx;
                b.y+=b.vy;
                b.vx*=.985f;
                b.vy*=.985f;

                if(b.x<25 || b.x>w-25) b.vx*=-.85f;
                if(b.y<25 || b.y>h-25) b.vy*=-.85f;

                if(Math.abs(b.vx)+Math.abs(b.vy)>.12f)
                    any=true;
                else {
                    b.vx=0;
                    b.vy=0;
                }
            }

            for(int i=0;i<balls.size();i++) {
                Ball a=balls.get(i);
                if(!a.active) continue;

                for(int j=i+1;j<balls.size();j++) {
                    Ball b=balls.get(j);
                    if(!b.active) continue;

                    float dx=b.x-a.x, dy=b.y-a.y;
                    float d=(float)Math.sqrt(dx*dx+dy*dy);
                    if(d>0 && d<radius*2) {
                        float nx=dx/d, ny=dy/d;
                        float av=a.vx*nx+a.vy*ny;
                        float bv=b.vx*nx+b.vy*ny;
                        float change=bv-av;
                        a.vx+=change*nx;
                        a.vy+=change*ny;
                        b.vx-=change*nx;
                        b.vy-=change*ny;
                    }
                }
            }

            float[][] holes = {
                {15,15},{w/2,15},{w-15,15},
                {15,h-15},{w/2,h-15},{w-15,h-15}
            };

            for(Ball b:balls) {
                if(!b.active) continue;

                for(float[] hole:holes) {
                    float dx=b.x-hole[0],dy=b.y-hole[1];
                    if(Math.sqrt(dx*dx+dy*dy)<radius*1.35f) {
                        RuleEngine.Result result =
                            RuleEngine.checkPocket(
                                b.type,remainingOwn);

                        if(result ==
                           RuleEngine.Result.CUE_BALL_SCRATCH) {
                            b.vx=0;
                            b.vy=0;
                            b.x=w*.22f;
                            b.y=h*.5f;
                            message="FOUL: Cue ball protected";
                        } else if(result ==
                           RuleEngine.Result.BLACK_BALL_TOO_EARLY) {
                            b.vx=0;
                            b.vy=0;
                            b.x=w*.88f;
                            b.y=h*.5f;
                            message="8 BALL TOO EARLY";
                        } else {
                            b.active=false;
                            if(b.type==
                               RuleEngine.BallType.OWN_BALL)
                                remainingOwn--;
                            message="Ball pocketed";
                        }
                        break;
                    }
                }
            }

            if(!any) {
                moving=false;
                message += " | Shot complete";
                updateInfo();
            }
        }

        void updateInfo() {
            info.setText(message+"\nYour balls remaining: "+
                remainingOwn);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_DOWN ||
               e.getAction()==MotionEvent.ACTION_MOVE) {
                aimX=e.getX()/getWidth();
                aimY=e.getY()/getHeight();
                invalidate();
                return true;
            }
            return true;
        }
    }
}
