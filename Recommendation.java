import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Recommendation {
    Map<Long, HashMap<String, Integer>> userData;

    public Recommendation(String filePath) {
        this.userData = new HashMap<>();
        this.parseCsvFile(filePath);
    }

    public void parseCsvFile(String csvFilePath) {
        Scanner file = null;
        int skipFirst = 0;
        String[] arr;
        try {
            File obj = new File(csvFilePath);
            file = new Scanner(obj);
        } catch (IOException e) {
            return;
        }
        while (file.hasNext()) {
            if (skipFirst == 0) {
                file.nextLine();
                skipFirst = 1;
                continue;
            }
            arr = file.nextLine().split(",");
            long id = Long.parseLong(arr[0]);
            if (this.userData.containsKey(id)) {
                if (this.userData.get(id).containsKey(arr[1])) {
                    this.userData.get(id).replace(arr[1], this.userData.
                            get(id).get(arr[1]) + Integer.parseInt(arr[3]));
                } else {
                    this.userData.get(id).put(arr[1], Integer.parseInt(arr[3]));
                }
            } else {
                this.userData.put(id, new HashMap<>());
                this.userData.get(id).put(arr[1], Integer.parseInt(arr[3]));
            }
        }
        for (Long i : this.userData.keySet()) {
            HashMap<String, Integer> sortedMap = new HashMap<>();
            int count = 0;
            ArrayList<Integer> top = new ArrayList<>(this.userData.get(i).values());
            top.sort(Comparator.reverseOrder());
            for (Integer num : top) {
                for (String y : this.userData.get(i).keySet()) {
                    if (count == 5) {
                        break;
                    }
                    if (this.userData.get(i).get(y).equals(num)) {
                        sortedMap.put(y, num);
                        count++;
                    }
                }
            }
            this.userData.replace(i, sortedMap);
        }
    }

    public String[] recommendNewArtists(List<String> artistList) {
        HashMap<Long, Double> ranking = new HashMap<>();
        ArrayList<Double> topScore = new ArrayList<>();
        ArrayList<Long> topUser = new ArrayList<>();
        ArrayList<String> aSet = new ArrayList<>();
        int iLength;
        int uLength;
        double score;
        int count = 0;
        if (this.userData.isEmpty()) {
            String[] arr = new String[10];
            return arr;
        }
        for (Long i : this.userData.keySet()) {
            Set<String> artSet = new HashSet<>(this.userData.get(i).keySet());
            Set<String> intersection = new HashSet<>(artistList);
            intersection.retainAll(artSet);
            iLength = intersection.size();
            Set<String> union = new HashSet<>(artistList);
            union.addAll(artSet);
            uLength = union.size();
            score = (double) iLength / uLength;
            ranking.put(i, score);
            topScore.add(score);
        }
        topScore.sort(Comparator.reverseOrder());
        for (Double num : topScore) {
            for (Long s : ranking.keySet()) {
                if (count == 3) {
                    break;
                }
                if ((double) ranking.get(s) == num) {
                    topUser.add(s);
                    count++;
                }
            }
        }
        for (Long d: topUser) {
            aSet.addAll(this.userData.get(d).keySet());
        }
        Set<String> alls = new HashSet<>(aSet);
        alls.removeAll(artistList);
        String[] output = new String[alls.size()];
        int index = 0;
        for (String s : alls) {
            if (index == 10) {
                break;
            }
            output[index] = s;
            index++;
        }
        return output;
    }
}
