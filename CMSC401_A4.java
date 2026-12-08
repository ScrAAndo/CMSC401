// Antonio Brozna
// CMSC401_A4

// Given: a row of N tiles. Each tile has a level (1, 2, 3, …).
// A move merges k ≥ 3 adjacent tiles of the same level t into one tile of level
// t+1.
// – The new tile takes the place of the group (the row gets shorter), and it
// can be merged
// again later with its neighbors.
// • A move that merges k tiles of level t earns k × t points.
// • You can make the moves in any order and stop at any time.
// – No new tiles arrive. Leftover tiles are fine.
// • Your goal is to maximize the total points. Output will show only the
// maximum total points

// //INPUT:
// 8 //The number of tiles, N, in the first line. N>=1, N<=500
// 3 //The level of each tile, from left to right, one per line (N lines).
// Level>=1, Level<=5. Only integer values
// 3
// 1
// 1
// 1
// 2
// 2
// 2

// Hint
// • Define the subproblems on a range of consecutive tiles
// – R(i,j,t) = max points to turn tiles i…j into a single tile of level t (or
// impossible)
// – A single tile i is already a tile of its own level (0 points)
// • Think about the last merge that creates the tile of level t: it combined k
// ≥ 3
// consecutive parts, each already turned into a tile of level t−1
// – You may need a helper table to split i…j into parts (keep track of the
// number of parts: 1, 2, or 3
// or more)
// • In the final row, each tile comes from a range of tiles turned into one
// tile (or an
// untouched tile): combine the ranges with a final DP over the row
// • Apply a dynamic programming method; algorithm should have O(N^3·L)
// complexity
// – N: number of tiles, L: number of possible levels. Since each merge needs ≥
// 3 tiles, L ≤ max
// input level + log3N (≤ 10 here)
// – Trying all orders of moves (brute force) is exponential: lower grade (at
// most 2) if your complexity
// is larger
// • Greedy solutions like making the move with the most points, merging the
// largest
// group, or always merging the leftmost group will not work always (Do not use
// these!!!). See Examples 1 and 2.

// Notes:
// Sounds like matrix chain.
// Max problem. Also, fits big time complexity because no way to not check every
// combo
// R(i,j,t) input


import java.util.*;
import java.io.*;

public class CMSC401_A4 {
    public static void main(String[] args){


//1. READ INPUT
Scanner sc = new Scanner(System.in);
int N = sc.nextInt();
int[] a = new int[N];
int maxInit = 0;
for (int i = 0; i < N; i++) {
    a[i] = sc.nextInt();
    maxInit = Math.max(maxInit, a[i]);
}
int maxL = maxInit + 7;

//2. ALLOCATE/INITIALIZE DP TABLES
final int NEG_INF = -1000000000;
int[][][] R = new int[N][N][maxL + 1];
int[][][][] P = new int[N][N][maxL + 1][4];

for (int i = 0; i < N; i++) {
    for (int j = 0; j < N; j++) {
        for (int t = 0; t <= maxL; t++) { 
            R[i][j][t] = NEG_INF;
            Arrays.fill(P[i][j][t], NEG_INF);
        }
    }
}

//Base Case
for (int i = 0; i < N; i++) {
    int t = a[i];
    R[i][i][t] = 0;
    P[i][i][t][1] = t;
}

//3. RUN MATRIX CHAIN DP (O(N^3 * L))
for (int len = 1; len <= N; len++) {
    for (int i = 0; i + len - 1 < N; i++) {
        int j = i + len - 1;

        for (int t = 1; t <= maxL; t++) {
            // 1. Merge 3+ tiles of level (t - 1) into one tile of level t
            if (t >= 2 && P[i][j][t - 1][3] > NEG_INF / 2) {
                R[i][j][t] = Math.max(R[i][j][t], P[i][j][t - 1][3]);
            }

            // 2. Initialize 1-part count with single tile cost + t
            if (R[i][j][t] > NEG_INF / 2) {
                P[i][j][t][1] = Math.max(P[i][j][t][1], R[i][j][t] + t);
            }

            // 3. Split [i..j] at m into (1 or 2+ parts) + (1 part)
            for (int m = i; m < j; m++) {
                if (P[m + 1][j][t][1] <= NEG_INF / 2) continue;
                int right = P[m + 1][j][t][1];

                if (P[i][m][t][1] > NEG_INF / 2) {
                    P[i][j][t][2] = Math.max(P[i][j][t][2], P[i][m][t][1] + right);
                }
                int leftTwoOrMore = Math.max(P[i][m][t][2], P[i][m][t][3]);
                if (leftTwoOrMore > NEG_INF / 2) {
                    P[i][j][t][3] = Math.max(P[i][j][t][3], leftTwoOrMore + right);
                }
            }
        }
    }
}

//4. COMBINE SEGMENTS INTO FINAL 1D DP
int[] dp = new int[N];
for (int j = 0; j < N; j++) {
    dp[j] = (j > 0) ? dp[j - 1] : 0; // leave tile j unmerged
    for (int i = 0; i <= j; i++) {
        int bestRange = NEG_INF;
        for (int t = 1; t <= maxL; t++) {
            bestRange = Math.max(bestRange, R[i][j][t]);
        }
        if (bestRange > NEG_INF / 2) {
            int prev = (i > 0) ? dp[i - 1] : 0;
            dp[j] = Math.max(dp[j], prev + bestRange);
        }
    }
}
System.out.println(dp[N - 1]);
    }
}