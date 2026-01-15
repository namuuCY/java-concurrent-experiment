public class FalseSharingTest {

	// 1. False Sharing 발생 객체 (변수들이 다닥다닥 붙어있음)
	static class SharedData {
		public volatile long a = 0;
		public volatile long b = 0;
	}

	// 2. Padding 적용 객체 (변수 사이에 64바이트 이상 빈 공간을 둠)
	static class PaddedData {
		public volatile long a = 0;
		// 중간에 의미 없는 변수들을 넣어 캐시 라인을 분리시킴 (CPU 캐시 라인 보통 64byte)
		public long p1, p2, p3, p4, p5, p6, p7, p8;
		public volatile long b = 0;
	}

	public static void main(String[] args) throws InterruptedException {
		testShared();
		testPadded();
	}

	private static void testShared() throws InterruptedException {
		SharedData data = new SharedData();
		long start = System.currentTimeMillis();

		Thread t1 = new Thread(() -> {
			for (long i = 0; i < 1_000_000_000; i++) data.a = i;
		});

		Thread t2 = new Thread(() -> {
			for (long i = 0; i < 1_000_000_000; i++) data.b = i;
		});

		t1.start(); t2.start();
		t1.join(); t2.join();

		System.out.println("일반 객체(False Sharing 발생): " + (System.currentTimeMillis() - start) + "ms");
	}

	private static void testPadded() throws InterruptedException {
		PaddedData data = new PaddedData();
		long start = System.currentTimeMillis();

		Thread t1 = new Thread(() -> {
			for (long i = 0; i < 100_000_000; i++) data.a = i;
		});

		Thread t2 = new Thread(() -> {
			for (long i = 0; i < 100_000_000; i++) data.b = i;
		});

		t1.start(); t2.start();
		t1.join(); t2.join();

		System.out.println("패딩 객체(캐시 라인 분리): " + (System.currentTimeMillis() - start) + "ms");
	}
}