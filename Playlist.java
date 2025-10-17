import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Stack;

public class Playlist {

    private String name;
    private int playingMode;
    private int playingIndex;
    private PlayableItem cur;
    private Stack<PlayableItem> history;
    private PriorityQueue<PlayableItem> freqListened;
    private ArrayList<PlayableItem> playlist;
    private ArrayList<PlayableItem> rPlaylist;
    private int temp;
    private PlayableItem firstItem;
    private int control;
    private ArrayList<PlayableItem> curList;

    public Playlist() {
        this.name = "Default";
        this.temp = 0;
        this.playingMode = 0;
        this.playingIndex = 0;
        this.history = new Stack<>();
        this.freqListened = new PriorityQueue<>(Comparator.reverseOrder());
        this.playlist = new ArrayList<>();
        this.rPlaylist = new ArrayList<>();
        this.control = 0;
    }

    public Playlist(String name) {
        this();
        this.setName(name);
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int size() {
        return playlist.size();
    }

    public String toString() {
        return this.getName() + "," + this.size() + " songs";
    }

    public void addPlayableItem(PlayableItem newItem) {
        if (control == 0) {
            this.cur = newItem;
            control = 1;
        }
        int rIndex = (int) (Math.random() * this.playlist.size());
        if (this.size() == 0) {
            this.playlist.add(newItem);
        } else {
            while (rIndex == 0) {
                rIndex = (int) (Math.random() * this.playlist.size());
            }
        }
        if (this.playingMode != 1) {
            this.playlist.add(newItem);
            this.freqListened.offer(newItem);
        } else {
            this.playlist.add(rIndex, newItem);
            this.freqListened.offer(newItem);
        }
    }

    public void addPlayableItem(ArrayList<PlayableItem> newItem) {
        for (PlayableItem n : newItem) {
            int rIndex = (int) (Math.random() * this.playlist.size());
            if (this.size() == 0) {
                this.playlist.add(n);
            } else {
                while (rIndex == 0) {
                    rIndex = (int) (Math.random() * this.playlist.size());
                }
            }
            if (this.playingMode != 1) {
                this.playlist.add(n);
                this.freqListened.offer(n);
            } else {
                this.playlist.add(rIndex, n);
                this.freqListened.offer(n);
            }
        }
    }

    public boolean removePlayableItem(int number) {
        if (number - 1 >= this.size() || number < 0) {
            return false;
        }
        if (this.playlist.get(number - 1) == this.cur) {
            for (int i = number; i < this.playlist.size(); i++) {
                if (this.playlist.get(i) == this.cur) {
                    this.playlist.remove(i);
                }
            }
            return false;
        }
        PlayableItem removed = this.playlist.remove(number - 1);
        this.playlist.remove(removed);
        this.freqListened.remove(removed);
        this.history.remove(removed);
        return true;
    }

    public void switchPlayingMode(int newMode) {
        this.temp = this.playingMode;
        if (this.playingMode == newMode) {
            return;
        }
        this.playingMode = newMode;
    }

    public ArrayList<String> getFiveMostPopular() {
        PriorityQueue<PlayableItem> mostPopular = new PriorityQueue
                <>(Comparator.reverseOrder());
        PriorityQueue<PlayableItem> topPopular = new
                PriorityQueue<>(Comparator.reverseOrder());
        Set<String> uniqueArtists = new HashSet<>();
        for (PlayableItem i : this.playlist) {
            mostPopular.offer(i);
        }
        for (PlayableItem i : mostPopular) {
            if (uniqueArtists.size() >= 5) {
                PlayableItem minElem = topPopular.peek();
                for (PlayableItem x : topPopular) {
                    if (x.compareTo(minElem) < 0) {
                        minElem = x;
                    }
                }
                if (i.compareTo(minElem) == 0) {
                    topPopular.offer(i);
                    uniqueArtists.add(i.getArtist());
                }
            } else {
                topPopular.offer(i);
                uniqueArtists.add(i.getArtist());
            }
        }
        ArrayList<String> uArtists = new ArrayList<>(uniqueArtists);
        if (uArtists.size() > 5) {
            uArtists.sort(Comparator.naturalOrder());
            return (ArrayList<String>) uArtists.subList(0, 5);
        } else {
            return uArtists;
        }
    }

        /**
         * Go to the last playing item
         */
    public void goBack() {
        if (history.isEmpty()) {
            System.out.println("No more step to go back");
        } else {
            this.cur = history.pop();
        }
    }

    public void play(int seconds) {
        if (control == 0) {
            if (this.playingMode != 2) {
                this.cur = this.playlist.get(0);
            } else {
                this.cur = this.freqListened.peek();
            }
            control = 1;
        }
        if (this.playlist.isEmpty()) {
            System.out.println("No more music to play.");
            return;
        }
        if (seconds <= 0) {
            System.out.println("Invalid seconds.");
            return;
        }
        int i = 0;
        while (i < seconds) {
            if (this.getNextPlayable() == null) {
                return;
            }
            System.out.println("Seconds " + i
                    + " : " + this.cur.getTitle()
                    + " start.");
            if (!this.cur.playable()) {
                i++;
                System.out.println("Seconds " + i + " : "
                        + this.cur.getTitle() + " complete.");
                this.history.push(this.cur);
                if (this.getNextPlayable() == null) {
                    break;
                }
                this.cur = this.getNextPlayable();
                this.playingIndex++;
                continue;
            }
            while (this.cur.play()) {
                i++;
                if (i >= seconds) {
                    break;
                }
            }
            System.out.println("Seconds " + i + " : "
                    + this.cur.getTitle() + " complete.");
            this.history.push(this.cur);
//                PlayableItem first = this.playlist.get(0);
            if (this.playingMode != 2 && this.temp == 2) {
                this.cur = this.playlist.get(0);
            } else if (this.playingMode == 2 && this.temp != 2) {
                this.cur = this.freqListened.peek();
            }
            if (this.getNextPlayable() == null) {
                break;
            }
            this.cur = this.getNextPlayable();
            this.playingIndex++;
            this.temp = this.playingMode;
        }
        System.out.println("No more music to play.");
    }

    public String showPlaylistStatus() {
        String message = "";
        for (int i = 0; i < this.size(); i++) {
            PlayableItem x = this.playlist.get(i);
            message = message.concat((i + 1) + "." + x.toString());
            if (i == this.playingIndex) {
                message += " - Currently play\n";
            } else {
                message += "\n";
            }
        }
        if (message.length() == 0) {
            return message;
        } else {
            return message.substring(0, message.length() - 1);
        }
    }

    public PlayableItem getNextPlayable() {
        if (this.temp != 2) {
            try {
                return this.playlist.get(this.playingIndex + 1);
            } catch (IndexOutOfBoundsException e) {
                return null;
            }
        } else {
            return this.freqListened.poll();
        }
    }
}
