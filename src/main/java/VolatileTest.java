public class VolatileTest {

	// 1. volatile이 없는 경우:
	// CPU가 성능 최적화를 위해 이 변수를 캐시에만 넣어두고 업데이트를 안 할 수 있음.
//	private static boolean running = true;

	// 2. volatile이 있는 경우 (주석 해제해서 테스트):
	private static volatile boolean running = true;

	public static void main(String[] args) throws InterruptedException {

		// Thread A: running이 true인 동안 계속 돔
		new Thread(() -> {
			System.out.println("Worker started...");
			while (running) {
				// 빈 루프
			}
			System.out.println("Worker finished!");
		}).start();

		// 잠시 대기 (Worker 스레드가 캐시를 생성할 시간을 줌)
		Thread.sleep(5000);

		// Thread B (Main): running을 false로 변경
		System.out.println("Main: Setting running to false");
		running = false;
	}
}