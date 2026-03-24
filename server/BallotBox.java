import java.util.Arrays;

public class BallotBox {
    private String[] candidates;
    private int[] candidateVotes;
    private int candidatePoolSize;

    /* Ballot Box Class
     *     This class is essentially two arrays with functions to describe them.
     *     It stores the inputted candidates and the number of votes they have 
     *     in the same indexed locations within their arrays, and the class 
     *     provides a bunch of function for retrieving these in a safe manner.
     */

    public BallotBox(String[] candidates) {
        this.candidates = candidates;
        this.candidatePoolSize = candidates.length;
        this.candidateVotes = new int[this.candidatePoolSize];
    }

    // Getter Functions =======================================================

    public String[] getCandidates() { return this.candidates; }
    // Candidates Getter

    public int getCandidatePoolSize() { return this.candidatePoolSize; }
    // Array Size Getter

    public int getCandidateVotes(String candidate) {
    // Candidate Votes Getter (using the candidates name)

        // Check if the input is a valid candidate, before attempting return
        if (!this.isCandidate(candidate)) {
            throw new IllegalArgumentException(
                "BallotBox.java: (getting candidate votes) Not a valid candidate - "
                    + candidate
            );
        } else {
            return this.candidateVotes[this.getCandidateIndex(candidate)];
        }
    }

    public int getCandidateVotes(int index) {
    // Candidate Votes Getter (using the candidates index)

        // Ensure the input is in range, before attempting return
        if (index < 0 || index >= this.getCandidatePoolSize()) {
            throw new IllegalArgumentException(
                "BallotBox.java: Index out of range - " + index 
            );
        } else {
            return this.candidateVotes[index];
        }
    }

    // Supporting Functions ===================================================

    public boolean isCandidate(String person) {
    // Candidate validation
        return Arrays.asList(this.candidates).contains(person);
    }

    private int getCandidateIndex(String candidate) {
    // Returns the index of the candidate, in it's array

        // Check that the input is a candidate, before returning
        if (!this.isCandidate(candidate)) {
            throw new IllegalArgumentException(
                "BallotBox.java: (getting candidate index) Not a valid candidate - "
                    + candidate
            );
        } else {
            return Arrays.asList(this.candidates).indexOf(candidate);
        }
    }

    // Server Functions =======================================================

    public String showPoll() {
    // Return the current status of the poll as string

        StringBuilder pollResults = new StringBuilder();
        pollResults.append("\n");

        // For every candidate, append their name, their votes, and a newline
        for (String candidate : this.getCandidates()) {
            System.out.println(candidate);
            pollResults.append(candidate).append(": ")
                .append(getCandidateVotes(candidate)).append("\n");
        }

        String results = pollResults.toString();
        return results;
    }

    public synchronized String castBallotFor(String candidate) { 
    // Submits vote, incrementing a candidates vote count

        // Check that the input is a candidate before attempting to increment
        if (!this.isCandidate(candidate)) {
            return "BallotBox.java: (casting ballot) Not a valid candidate - "
                + candidate;
        } else {
            this.candidateVotes[this.getCandidateIndex(candidate)]++;
            return "Ballot cast for " + candidate;
        }
    }
}