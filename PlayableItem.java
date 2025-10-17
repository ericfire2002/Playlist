/**
 * <b>May not add any accessor/mutator for this class</b>
 */
public class PlayableItem implements Comparable<PlayableItem> {
    private int lastPlayedTime;
    private int totalPlayTime;
    private String endpoint;
    private String title;
    private String artist;
    private int popularity;
    private int playedCounts;

    public PlayableItem(int lastTime, int totalPlayTime,
                        String endpoint, String title, String artist, int popularity) {
        this.lastPlayedTime = lastTime;
        this.totalPlayTime = totalPlayTime;
        this.endpoint = endpoint;
        this.title = title;
        this.artist = artist;
        this.popularity = popularity;
        this.playedCounts = 0;
    }

    public String getArtist() {
        return this.artist;
    }
    public String getTitle() {
        return this.title;
    }
    public int getPopularity() {
        return this.popularity;
    }
    public void setPopularity(int pop) {
        this.popularity = pop;
    }
    public boolean playable() {
        return this.lastPlayedTime != this.totalPlayTime;
    }
    public boolean play() {
        if (this.playable()) {
            this.lastPlayedTime++;
        } else {
            this.playedCounts++;
            this.lastPlayedTime = 0;
        }
        return this.playable();
    }
    public boolean equals(PlayableItem another) {
        return this.getTitle().equals(another.getTitle())
                && this.getArtist().equals(another.getArtist())
                && this.totalPlayTime == another.totalPlayTime
                && this.endpoint.equals(another.endpoint);
    }

    public String toString() {
        return this.title + "," + this.endpoint + ","
                + this.lastPlayedTime + ","
                + this.totalPlayTime + "," + this.getArtist() + ","
                + this.getPopularity()
                + "," + this.playedCounts;
    }
    public int compareTo(PlayableItem o) {
        return Integer.compare(this.playedCounts, o.playedCounts);
    }
}
