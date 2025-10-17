import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.io.File;
import java.util.Scanner;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
public class MusicDatabase {

    private Hashtable<String, ArrayList<PlayableItem>> data;
    private TreeMap<String, ArrayList<PlayableItem>> artists;
    private int size;
    private String filepath;
    private File file;
    private String pName;

    public MusicDatabase() {
        this.filepath = "UserData.csv";
        this.file = new File(this.filepath);
        this.file.setWritable(true);
        this.file.setReadable(true);
        this.data = new Hashtable<>();
        this.artists = new TreeMap<>();
        this.size = 0;
        this.pName = "myPlaylist";
    }

    public boolean addSongs(File inputFile) {
        int firstSkip = 0;
        try {
            Scanner myReader = new Scanner(inputFile);
            while (myReader.hasNext()) {
                if (firstSkip == 0) {
                    myReader.nextLine();
                    firstSkip = 1;
                }
                String[] arr = myReader.nextLine().split(",");
                addSongs(arr[2], arr[3], Integer.parseInt
                        (arr[4]), Integer.parseInt(arr[5]), arr[7]);
            }
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    public void addSongs(String name, String artist, int duration,
                         int popularity, String endpoint) {
        PlayableItem nPI = new PlayableItem(0, duration, endpoint, name, artist, popularity);
        if (data.containsKey(name) && artists.containsKey(artist)) {
            for (PlayableItem n1 : data.get(name)) {
                if (n1.equals(nPI)) {
                    n1.setPopularity(nPI.getPopularity());
                    return;
                }
            }
            data.get(name).add(nPI);
            artists.get(artist).add(nPI);
        } else if (data.containsKey(name) && !artists.containsKey(artist)) {
            for (PlayableItem n1 : data.get(name)) {
                if (n1.equals(nPI)) {
                    n1.setPopularity(nPI.getPopularity());
                    return;
                }
            }
            data.get(name).add(nPI);
            ArrayList<PlayableItem> oneItem = new ArrayList<>();
            oneItem.add(nPI);
            artists.put(artist, oneItem);
        } else {
            ArrayList<PlayableItem> nArr =  new ArrayList<>();
            nArr.add(nPI);
            data.put(nPI.getTitle(), nArr);
            artists.put(nPI.getArtist(), nArr);
        }
        this.size++;
    }

    public ArrayList<PlayableItem> partialSearchBySongName(String name) {
        ArrayList<PlayableItem> all = new ArrayList<>();
        for (String n2 : data.keySet()) {
            if (n2.contains(name) && data.containsKey(n2)) {
                all.addAll(data.get(n2));
            }
        }
        return all;
    }

    public ArrayList<PlayableItem> partialSearchByArtistName(String name) {
        ArrayList<PlayableItem> all = new ArrayList<>();
        ArrayList<Integer> p = new ArrayList<>();
        ArrayList<PlayableItem> sortedAll = new ArrayList<>();
        System.out.println("gettingAllArtists..." + artists);
        for (String n2: artists.keySet()) {
            System.out.println(n2);
            if (n2.contains(name)) {
                all.addAll(artists.get(n2));
            }
        }
        System.out.println("allSongs" + all);
        for (PlayableItem s : all) {
            p.add(s.getPopularity());
        }
        Set<Integer> set1 = new HashSet<>(p);
        ArrayList<Integer> intArr = new ArrayList<>(set1);
        intArr.sort(Comparator.naturalOrder());
        Map<Integer, ArrayList<PlayableItem>> popularityMap = new HashMap<>();
        for (PlayableItem x: all) {
            if (!popularityMap.containsKey(x.getPopularity())) {
                ArrayList<PlayableItem> singleItem = new ArrayList<>();
                singleItem.add(x);
                popularityMap.put(x.getPopularity(), singleItem);
            } else {
                ArrayList<PlayableItem> updated = new ArrayList<>();
                updated.addAll(popularityMap.get(x.getPopularity()));
                updated.add(x);
                popularityMap.put(x.getPopularity(), updated);
            }
        }
        System.out.println(intArr);
        for (Integer n : intArr) {
            sortedAll.addAll(popularityMap.get(n));
        }
        System.out.println(sortedAll);
        return sortedAll;
    }

    public ArrayList<PlayableItem> searchHighestPopularity(int threshold) {
        ArrayList<PlayableItem> nArr = new ArrayList<>();
        ArrayList<PlayableItem> sortedArr = new ArrayList<>();
        ArrayList<Integer> p = new ArrayList<>();
        for (ArrayList<PlayableItem> n1 : data.values()) {
            for (PlayableItem e : n1) {
                if (e.getPopularity() >= threshold) {
                    nArr.add(e);
                }
            }
        }
        for (PlayableItem s : nArr) {
            p.add(s.getPopularity());
        }
        p.sort(Comparator.naturalOrder());
        for (Integer n : p) {
            for (PlayableItem x : nArr) {
                if (x.getPopularity() == n) {
                    sortedArr.add(x);
                }
            }
        }
        return sortedArr;
    }

    public ArrayList<PlayableItem> getRecommendedSongs(List<String> fiveArtists) {
        ArrayList<PlayableItem> songs = new ArrayList<>();
        String[] ats;
        ArrayList<PlayableItem> sortedArr = new ArrayList<>();
        ArrayList<Integer> p = new ArrayList<>();
        Recommendation recommender = new Recommendation("UserData.csv");
        recommender.parseCsvFile("UserData.csv");
        ats = recommender.recommendNewArtists(fiveArtists);
        for (String at : ats) {
            songs.addAll(this.partialSearchByArtistName(at));
        }
        for (PlayableItem s : songs) {
            p.add(s.getPopularity());
        }
        p.sort(Comparator.naturalOrder());
        int count = 0;
        for (Integer n : p) {
            for (PlayableItem x : songs) {
                if (count == 10) {
                    break;
                }
                if (x.getPopularity() == n) {
                    sortedArr.add(x);
                    count++;
                }
            }
        }
        return sortedArr;
    }
    public int size() {
        return this.size;
    }
}
