package game;

public class Timer extends Thread {

    private volatile boolean running = true; // zamanlayicinin calisip calismadigini kontrol eder
    private int seconds = 0;
    private TimerUpdateListener listener;

    public interface TimerUpdateListener {
        void onTimeUpdate(int seconds);
    }
    public Timer(TimerUpdateListener listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            seconds++;
            listener.onTimeUpdate(seconds);
        }
    }
    public void stopTimer() {
        running = false;
    } // zamanlayi durur cunku dongu biter bu method cagirildiginda
}   // dinleyiciye haber veren ve oyun icinde gecen her sureyi artiran bi arka plan is parcacigidir bu class
