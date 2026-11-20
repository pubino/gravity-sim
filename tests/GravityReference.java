package gravity;

import java.awt.Graphics;
import java.lang.reflect.Field;

/** Steps the original desktop simulation without constructing its controls. */
public final class GravityReference extends GravityCanvas {
    private int remaining;

    @Override
    public void paint(Graphics graphics) {
        if (--remaining == 0) {
            stop();
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Field running = GravityCanvas.class.getDeclaredField("running");
        running.setAccessible(true);
        double[][] inputs = {
            {10, 0, 0, 0, -0.3, 1, 1, 0, 0, 3},
            {2, -0.6, 0.4, 0.8, -1.1, 4, 1.3, 0.2, -0.4, 0.6},
            {3, 0, 0, 0, 0, 0, 1, 0, 0, 1}
        };
        for (int sample = 0; sample < inputs.length; sample++) {
            double[] v = inputs[sample];
            GravityReference model = new GravityReference();
            model.setData(v[0], v[5], v[1], v[6], v[2], v[7], v[3], v[8], v[4], v[9]);
            int previous = 0;
            for (int step : new int[]{0, 1, 2, 16, 120}) {
                if (step > previous) {
                    model.remaining = step - previous;
                    running.setBoolean(model, true);
                    model.run();
                }
                for (int i = 0; i < 2; i++) {
                    Body body = model.p[i];
                    System.out.println(sample + "," + step + "," + i + "," + body.x + ","
                        + body.y + "," + body.vx + "," + body.vy + "," + body.rad);
                }
                previous = step;
            }
        }
    }
}
