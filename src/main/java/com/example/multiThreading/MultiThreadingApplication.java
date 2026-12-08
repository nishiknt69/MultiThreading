package com.example.multiThreading;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Instant;
import java.util.concurrent.*;



@SpringBootApplication
@Slf4j
@EnableScheduling
@EnableAsync
public class MultiThreadingApplication implements CommandLineRunner{

	@Autowired
	private TaskScheduler taskScheduler;

	public static void main(String[] args) throws InterruptedException, ExecutionException {
		SpringApplication.run(MultiThreadingApplication.class, args);

//		learnFuture();

//		learnCompletableFuture();

//		learnCF2();
//		log.info("After the method call");

	}

	static void learnThread() throws InterruptedException {
		log.info("Before thread, Name of the thread: {}, State: {}", Thread.currentThread().getName(), Thread.currentThread().getState());

		Thread workedThread = new Thread( () -> {
			log.info("Inside the thread, Name of the thread: {}, State: {}", Thread.currentThread().getName(), Thread.currentThread().getState());
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

		workedThread.start();
		workedThread.join(); // block the main thread
		log.info("After thread, State of worker: {}", workedThread.getState());
	}

	/*@Override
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

	*/

	static void learnFuture() throws ExecutionException, InterruptedException {
		ExecutorService executorService = Executors.newFixedThreadPool(4);
		try{
			Future<String> myNameFuture = executorService.submit(MultiThreadingApplication::getName);

			String name = myNameFuture.get(); // block the calling thread
			log.info("My name is: {}", name);
		}
		finally {
			executorService.shutdown();
		}
	}

	static void learnCompletableFuture(){
		CompletableFuture<String> myNameCF = CompletableFuture
				.supplyAsync(() -> getName())
						.thenApply(name -> name.toUpperCase());


		myNameCF.thenAccept(name -> {
			log.info("Got the name: {}", name);
		});
	}

	static void learnCF2(){
		CompletableFuture<String> nameFuture = CompletableFuture.supplyAsync( () -> getName());
		CompletableFuture<String> addressFuture = CompletableFuture.supplyAsync( () -> getAddress());

		CompletableFuture.allOf(nameFuture, addressFuture);

		log.info("Got the name: {} and address here: {}", nameFuture.join(), addressFuture.join());
	}

	static String getName(){
		try {
			log.info("Inside NameFuture: {}", Thread.currentThread().getState());
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}

		return "Nishikant";
	}

	static String getAddress(){
		try {
			log.info("Inside AddressFuture: {}", Thread.currentThread().getState());
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}

		return "New Delhi";
	}


	@Override
	public void run(String... args) throws Exception {
		taskScheduler.schedule( () -> {
			log.info("Running after 2 sec");
		}, Instant.ofEpochSecond(2));
	}
}
