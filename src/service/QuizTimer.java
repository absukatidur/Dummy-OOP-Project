package service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.LongConsumer;
import javax.swing.SwingUtilities;

public class QuizTimer implements Runnable {

    private int idAttempt;
    private LocalDateTime batasWaktu;
    private AutoGradingService gradingService;

    private LongConsumer onTick;
    private Runnable onFinish;

    private volatile boolean running;
    private Thread thread;

    public QuizTimer(
            int idAttempt,
            LocalDateTime batasWaktu,
            AutoGradingService gradingService,
            LongConsumer onTick,
            Runnable onFinish) {

        this.idAttempt = idAttempt;
        this.batasWaktu = batasWaktu;
        this.gradingService = gradingService;
        this.onTick = onTick;
        this.onFinish = onFinish;
    }

    public void start() {
        if (running) {
            return;
        }

        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void stop() {
        running = false;

        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (running) {
            long remainingSeconds = Duration.between(
                    LocalDateTime.now(),
                    batasWaktu
            ).getSeconds();

            if (remainingSeconds <= 0) {
                running = false;

                gradingService.waktuHabis(idAttempt);

                if (onFinish != null) {
                    SwingUtilities.invokeLater(onFinish);
                }

                break;
            }

            if (onTick != null) {
                SwingUtilities.invokeLater(
                        () -> onTick.accept(remainingSeconds)
                );
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public boolean isRunning() {
        return running;
    }
}
