import java.util.*;

public final class Engine {
  public interface Store {
    byte[] read(int key);

    void write(int key, byte[] data);
  }

  private static final class Page {
    byte[] data;
    boolean dirty;
    int pins;

    Page(byte[] raw) {
      data = raw.clone();
    }
  }

  private final Map<Integer, Page> pages = new HashMap<>();
  private final LinkedHashSet<Integer> cold = new LinkedHashSet<>(), hot = new LinkedHashSet<>();
  private final int capacity;
  private final Store disk;

  public Engine(int capacity, Store disk) {
    if (capacity < 2) throw new IllegalArgumentException();
    this.capacity = capacity;
    this.disk = disk;
  }

  private void flush(int k) {
    Page p = pages.get(k);
    if (p.dirty) {
      disk.write(k, p.data.clone());
      p.dirty = false;
    }
  }

  public synchronized void sync() {
    for (int k : pages.keySet()) flush(k);
  }

  private int victim() {
    for (var segment : List.of(cold, hot))
      for (int k : segment) if (pages.get(k).pins == 0) return k;
    throw new IllegalStateException("all pinned");
  }

  public synchronized Lease pin(int k) {
    Page p = pages.get(k);
    if (p == null) {
      p = new Page(disk.read(k));
      if (pages.size() == capacity) {
        int v = victim();
        flush(v);
        pages.remove(v);
        cold.remove(v);
        hot.remove(v);
      }
      pages.put(k, p);
      cold.add(k);
    } else {
      cold.remove(k);
      hot.remove(k);
      hot.add(k);
      if (hot.size() > capacity - 1) cold.add(hot.removeFirst());
    }
    p.pins++;
    return new Lease(p);
  }

  public final class Lease implements AutoCloseable {
    private Page page;

    private Lease(Page p) {
      page = p;
    }

    private void valid() {
      if (page == null) throw new IllegalStateException("closed");
    }

    public byte[] get() {
      synchronized (Engine.this) {
        valid();
        return page.data.clone();
      }
    }

    public void put(byte[] data) {
      synchronized (Engine.this) {
        valid();
        page.data = data.clone();
        page.dirty = true;
      }
    }

    public void close() {
      synchronized (Engine.this) {
        if (page != null) {
          page.pins--;
          page = null;
        }
      }
    }
  }
}
