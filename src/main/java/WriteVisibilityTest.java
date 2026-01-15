import java.util.concurrent.CountDownLatch;

public class WriteVisibilityTest {

	// volatile이 없음! (CPU 캐시/버퍼 최적화 허용)
//	static int x = 0, y = 0;
	// volatile이 있음! (CPU 캐시는 무시하고 무조건 메모리를 확인한다)
	static volatile int x = 0, y = 0;
	static int a = 0, b = 0;

	public static void main(String[] args) throws InterruptedException {
		int count = 0;

		while (true) {
			count++;

			// 변수 초기화
			x = 0; y = 0;
			a = 0; b = 0;

			CountDownLatch startSignal = new CountDownLatch(1);
			CountDownLatch endSignal = new CountDownLatch(2);

			// Thread 1
			Thread t1 = new Thread(() -> {
				try {
					startSignal.await(); // 동시 시작 대기
				} catch (InterruptedException e) {}

				// [핵심]
				// 1. x에 1을 씀 (하지만 RAM 반영은 지연될 수 있음 -> Write Buffer)
				x = 1;

				// 2. y를 읽음 (x 쓰기가 RAM 가기 전에 이게 먼저 실행될 수 있음)
				a = y;

				endSignal.countDown();
			});

			// Thread 2
			Thread t2 = new Thread(() -> {
				try {
					startSignal.await();
				} catch (InterruptedException e) {}

				// [핵심]
				// 1. y에 1을 씀 (RAM 반영 지연 가능)
				y = 1;

				// 2. x를 읽음 (y 쓰기보다 먼저 실행될 수 있음)
				b = x;

				endSignal.countDown();
			});

			t1.start();
			t2.start();
			startSignal.countDown(); // 땅! 시작
			endSignal.await();       // 두 스레드 끝날 때까지 대기

			// 결과 확인
			// 만약 CPU가 즉시 RAM에 썼다면, (0, 0)은 절대 나올 수 없음.
			if (a == 0 && b == 0) {
				System.out.println("발견! " + count + "번째 시도에서 (0, 0) 발생");
				System.out.println("원인: CPU가 x=1, y=1을 썼지만, RAM에 반영하기 전에(Store Buffer) 읽기를 먼저 수행함.");
				break;
			}
		}
	}
}