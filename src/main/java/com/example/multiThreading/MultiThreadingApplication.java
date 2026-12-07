package com.example.multiThreading;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.concurrent.*;



@SpringBootApplication
@Slf4j
public class MultiThreadingApplication implements CommandLineRunner{

	public static void main(String[] args) throws InterruptedException {
		SpringApplication.run(MultiThreadingApplication.class, args);

//		log.info("Before thread, Name of the thread: {}, State: {}", Thread.currentThread().getName(), Thread.currentThread().getState());
//
//		Thread workedThread = new Thread( () -> {
//			log.info("Inside the thread, Name of the thread: {}, State: {}", Thread.currentThread().getName(), Thread.currentThread().getState());
//            try {
//                Thread.sleep(5000);
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//        });
//
//		workedThread.start();
//		workedThread.join(); // block the main thread
//		log.info("After thread, State of worker: {}", workedThread.getState());
	}


	@Override
	public void run(String... args) throws Exception {
		ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(4, 6,
				2, TimeUnit.SECONDS, new ArrayBlockingQueue<>(10),
				new RejectedExecutionHandler() {
					@Override
					public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
						log.info("Thread rejected... Retrying..");
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
						executor.submit(r); // retry
                    }
				});

		log.info("Starting main Thread -> {}", Thread.currentThread().getName());

		ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(6,
				new ThreadFactory() {
					@Override
					public Thread newThread(Runnable r) {
						log.info("");
						return new Thread(r, "thread"+System.nanoTime());
					}
				});

		scheduledThreadPoolExecutor.schedule(new LongRunningTask("schedule task"), 4, TimeUnit.SECONDS);

//		for(int i = 0 ; i < 20 ; i++){
//			threadPoolExecutor.submit(new LongRunningTask(i+""));
////			Thread.sleep(1000);
//		}

		log.info("Ending main Thread -> {}", Thread.currentThread().getName());
	}





}
