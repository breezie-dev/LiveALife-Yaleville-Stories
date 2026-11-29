package yaleville.model;

// Interface: sesuatu yang terbuka berdasarkan kondisi permainan (achievement, hadiah nyata)
public interface Unlockable {
    void refresh(Game game);
    boolean isUnlocked();
    String getName();
    String getDescription();
}
