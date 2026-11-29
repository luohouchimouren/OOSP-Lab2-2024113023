import java.util.Arrays;

/**
 * 题目5：统计非空子序列的数量，使子序列最小值与最大值之和不超过 target。
 * 题目来源：https://github.com/HanchuanXu/OOSP-Lab2-2026
 *
 * 评审意见（评审人：2024113258 孙戴琛）：
 * 1. 整体算法正确：排序后双指针 + 二分上界，时间复杂度 O(n log n)，取模与 long 防溢出处理到位。
 * 2. 建议：pretreatment() 每次调用都会重算 2^i，若 nums 被多次调用可改为只计算一次（惰性初始化），
 *    避免重复 O(MAX_N) 开销。
 * 3. pretreatment() 与 binarySearch() 可以考虑收窄为 private；当前为 public 仅因测试类直接调用，
 *    可改为通过 numSubseq() 间接测试，减少对外暴露的实现细节。
 * 4. 已补充一个缺失的边界测试：nums 为 null 时返回 0（原测试未覆盖 null 分支）。
 */
public class Solution5 {
    private static final int MOD = 1_000_000_007;
    private static final int MAX_N = 100_005;

    // pow2[i] 表示 2 的 i 次方对 MOD 取模后的结果。
    private final int[] pow2 = new int[MAX_N];

    public int numSubseq(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        pretreatment();
        Arrays.sort(nums);

        long answer = 0L;
        // 必须检查到最后一个元素：单个元素本身也可能构成合法子序列。
        for (int left = 0; left < nums.length && 2L * nums[left] <= target; left++) {
            int maxAllowed = target - nums[left];
            // upperBound 返回第一个大于 maxAllowed 的位置。
            int rightExclusive = binarySearch(nums, maxAllowed);
            int right = rightExclusive - 1;

            if (right >= left) {
                int exponent = right - left;
                answer = (answer + pow2[exponent]) % MOD;
            }
        }

        return (int) answer;
    }

    /** 预处理 2^i mod MOD。 */
    public void pretreatment() {
        pow2[0] = 1;
        for (int i = 1; i < MAX_N; i++) {
            // 使用 long 防止 int 左移溢出后再取模造成错误。
            pow2[i] = (int) ((pow2[i - 1] * 2L) % MOD);
        }
    }

    /**
     * 返回有序数组 nums 中第一个大于 target 的元素下标（upper bound）。
     * 若所有元素均不大于 target，则返回 nums.length。
     */
    public int binarySearch(int[] nums, int target) {
        int low = 0;
        int high = nums.length; // 半开区间 [low, high)

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
