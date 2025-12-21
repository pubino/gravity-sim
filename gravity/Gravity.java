package gravity;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.util.*;
import java.io.*;
import java.text.*;

import myutil.*;
import myutil.Format;

public class Gravity extends Panel implements ActionListener, SimApp
{
	TextField M1;
	TextField M2;
	TextField X1;
	TextField X2;
	TextField Y1;
	TextField Y2;
	TextField VX1;
	TextField VX2;
	TextField VY1;
	TextField VY2;

	Button START;
	Button STOP;

	GridPanel gp;
	Panel bp;
	GravityCanvas gc;

        public static void main(String[] args) {
                new AppletFrame(new Gravity(), 500, 500);
        }

	public void init()
	{
	    setFont(new Font("Courier", Font.BOLD, 12));
	    setBackground(Color.white);

	    M1  = new TextField("10", 5);
	    M2  = new TextField("1",  5);
	    X1  = new TextField("0",  5);
	    X2  = new TextField("1",  5);
	    Y1  = new TextField("0",  5);
	    Y2  = new TextField("0",  5);
	    VX1  = new TextField("0", 5);
	    VX2  = new TextField("0", 5);
	    VY1  = new TextField("-0.3", 5);
	    VY2  = new TextField("3", 5);

	    START = new Button("Start");
	    STOP  = new Button("Stop");

	    START.addActionListener( this );
	    STOP.addActionListener( this );

	    gp = new GridPanel();
	    gc = new GravityCanvas();

	    gp.add(new Label("Earth"), 1,3);
	    gp.add(new Label("Moon"),  1,4);
	    gp.add(new Label("Mass"),  2,2);
	    gp.add(M1,                 2,3);
	    gp.add(M2,                 2,4);
	    gp.add(new Label("X-Pos"), 3,2);
	    gp.add(X1,                 3,3);
	    gp.add(X2,                 3,4);
	    gp.add(new Label("Y-Pos"), 4,2);
	    gp.add(Y1,                 4,3);
	    gp.add(Y2,                 4,4);
	    gp.add(new Label("X-Vel"), 5,2);
	    gp.add(VX1,                5,3);
	    gp.add(VX2,                5,4);
	    gp.add(new Label("Y-Vel"), 6,2);
	    gp.add(VY1,                6,3);
	    gp.add(VY2,                6,4);

	    gp.add(START, 1,5);
	    gp.add(STOP,  2,5);

	    add(gp);
	    add(gc);

	    gc.setSize(300,300);
	}

	public void start() {
		// No-op for this simulation
	}

        public void actionPerformed(ActionEvent e)
        {
		double m1, m2, x1, x2, y1, y2, vx1, vx2, vy1, vy2;

		if (e.getSource() == START) {
			m1  = SL.atof(M1.getText());
			m2  = SL.atof(M2.getText());
			x1  = SL.atof(X1.getText());
			x2  = SL.atof(X2.getText());
			y1  = SL.atof(Y1.getText());
			y2  = SL.atof(Y2.getText());
			vx1 = SL.atof(VX1.getText());
			vx2 = SL.atof(VX2.getText());
			vy1 = SL.atof(VY1.getText());
			vy2 = SL.atof(VY2.getText());
			gc.setData(m1,m2,x1,x2,y1,y2,vx1,vx2,vy1,vy2);
			gc.start();
		} else if (e.getSource() == STOP) {
			gc.stop();
                }
        }

	public void stop()
	{
		gc.stop();
	}
}

class Body
{
	double m;
	double x;
	double y;
	double vx;
	double vy;
	double ax;
	double ay;
	double rad;
}

class GravityCanvas extends Canvas implements Runnable
{
	int n;
	Body[] p;

	public GravityCanvas()
	{
		n = 2;
		p = new Body[n];
		for (int j=0; j<n; j++) p[j] = new Body();
	}

	private volatile Thread myThread = null;
	private volatile boolean running = false;

	public void start() {
	    if (myThread == null) {
		running = true;
		myThread = new Thread(this, "Planets");
		myThread.start();
	    }
	}

	public void stop()
	{
	    running = false;
	    if (myThread != null) {
		myThread.interrupt();
		myThread = null;
	    }
	}

	public void run()
	{
		int i, j;

		double G = 1; // 1/p[0].m;
		double t = 0;
		double dt = 0.03;

		while (running) {
		    t += dt/2;
		    for (j=0; j<n; j++) {
			p[j].x += p[j].vx * dt;
			p[j].y += p[j].vy * dt;
		    }
		    t += dt/2;
		    paint(getGraphics());
		    for (j=0; j<n; j++) {
			p[j].ax = 0; p[j].ay = 0;
			for (i=0; i<n; i++) {
			    if (i != j) {
				double r3 = dist3( p[i], p[j] );
				p[j].ax -= G * p[i].m * (p[j].x - p[i].x)/r3;
				p[j].ay -= G * p[i].m * (p[j].y - p[i].y)/r3;
			    }
			}
		    }
		    for (j=0; j<n; j++) {
			p[j].vx += p[j].ax * dt;
			p[j].vy += p[j].ay * dt;
		    }

		    try { Thread.sleep(10); }
		    catch( InterruptedException e ) {
			break;
		    }
		}
	}

	public void setData(double m0, double m1,
			    double x0, double x1,
			    double y0, double y1,
			    double vx0, double vx1,
			    double vy0, double vy1)
	{
		int i, j;

		p[0].m = m0;
		p[0].x = x0;
		p[0].y = y0;
		p[0].vx = vx0;
		p[0].vy = vy0;

		p[1].m = m1;
		p[1].x = x1;
		p[1].y = y1;
		p[1].vx = vx1;
		p[1].vy = vy1;

		for (j=0; j<n; j++) {
			p[j].rad = Math.pow(p[j].m, 1./3.)/20;
		}
	}

	double dist3( Body pi, Body pj )
	{
		double r;
		double xdiff = pi.x - pj.x;
		double ydiff = pi.y - pj.y;
		r = Math.sqrt(xdiff*xdiff + ydiff*ydiff);
		return r*r*r;
	}

	public void paint (Graphics g)
	{
		int j;

	        GL.ginit(getGraphics(), getSize().width, getSize().height,
				this);
                GL.ortho2( -2, 2, -2, 2 );

		GL.color(Color.black);
		GL.clear();

		GL.color(Color.white);
		for (j=0; j<n; j++) {
			GL.circf(p[j].x, p[j].y, p[j].rad);
		}

		GL.swapbuffers();
	}
}
