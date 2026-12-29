package dev.lexy.client;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Deque;
public final class LexyCpsTracker {
    private static final long WINDOW_MS=1000L;
    private static final Deque<Long> LEFT=new ArrayDeque<>(),RIGHT=new ArrayDeque<>();
    private LexyCpsTracker(){}
    public static synchronized void record(int button){
        long now=System.currentTimeMillis();
        if(button==GLFW.GLFW_MOUSE_BUTTON_LEFT)LEFT.addLast(now);
        else if(button==GLFW.GLFW_MOUSE_BUTTON_RIGHT)RIGHT.addLast(now);
        trim(now);
    }
    public static synchronized int leftCps(){long now=System.currentTimeMillis();trim(now);return LEFT.size();}
    public static synchronized int rightCps(){long now=System.currentTimeMillis();trim(now);return RIGHT.size();}
    private static void trim(long now){
        while(!LEFT.isEmpty()&&now-LEFT.peekFirst()>WINDOW_MS)LEFT.removeFirst();
        while(!RIGHT.isEmpty()&&now-RIGHT.peekFirst()>WINDOW_MS)RIGHT.removeFirst();
    }
}