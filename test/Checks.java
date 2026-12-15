import java.util.*;

public class Checks {
  public static void main(String[] args) throws Exception {
    int[] loads = {0};
    boolean[] fail = {true};
    var disk = new HashMap<Integer, byte[]>();
    Engine c =
        new Engine(
            2,
            new Engine.Store() {
              public byte[] read(int k) {
                if (k == 1) loads[0]++;
                return disk.getOrDefault(k, new byte[1]);
              }

              public void write(int k, byte[] v) {
                if (fail[0]) throw new IllegalStateException();
                disk.put(k, v);
              }
            });
    var p = c.pin(1);
    p.put(new byte[] {42});
    var q = c.pin(2);
    try {
      c.pin(3);
      throw new AssertionError();
    } catch (IllegalStateException ok) {
    }
    p.close();
    try {
      c.pin(4);
      throw new AssertionError();
    } catch (IllegalStateException ok) {
    }
    fail[0] = false;
    c.sync();
    assert disk.get(1)[0] == 42;
    q.close();
    c.pin(1).close();
    for (int i = 3; i < 99; i++) c.pin(i).close();
    assert loads[0] == 1;
    try {
      p.get();
      throw new AssertionError();
    } catch (IllegalStateException ok) {
    }
    System.out.println("All assertions passed");
  }
}
