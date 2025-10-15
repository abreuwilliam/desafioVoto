package desafio.projeto.desafio.component;


import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

@Component
public class SessaoScheduler {

    private final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

    public SessaoScheduler() {
        scheduler.setPoolSize(2);
        scheduler.initialize();
    }

    public ScheduledFuture<?> agendarFechamento(Runnable task, Instant time) {
        return scheduler.schedule(task, time);
    }
}