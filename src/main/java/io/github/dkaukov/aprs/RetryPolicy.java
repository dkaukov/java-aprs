/*
 * This file is licensed under the GNU General Public License v3.0.
 *
 * You may obtain a copy of the License at
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 */

package io.github.dkaukov.aprs;

/** Immutable retry settings for outgoing direct messages. */
public final class RetryPolicy {
    /** The controller's original policy: five retries, starting after 15 seconds, for 10 minutes. */
    public static final RetryPolicy DEFAULT = new RetryPolicy(5, 15_000L, 600_000L);

    private final int maxRetries;
    private final long initialRetryDelayMs;
    private final long messageTimeoutMs;

    /**
     * @param maxRetries accepted retransmissions after the initial send; zero disables retries
     * @param initialRetryDelayMs delay before the first retry; later delays double
     * @param messageTimeoutMs absolute lifetime from the initial send, including offline time
     * @throws IllegalArgumentException if the count is negative or either duration is not positive
     */
    public RetryPolicy(int maxRetries, long initialRetryDelayMs, long messageTimeoutMs) {
        if (maxRetries < 0 || initialRetryDelayMs <= 0 || messageTimeoutMs <= 0) {
            throw new IllegalArgumentException("Invalid retry policy");
        }
        this.maxRetries = maxRetries;
        this.initialRetryDelayMs = initialRetryDelayMs;
        this.messageTimeoutMs = messageTimeoutMs;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public long getInitialRetryDelayMs() {
        return initialRetryDelayMs;
    }

    public long getMessageTimeoutMs() {
        return messageTimeoutMs;
    }

    long delayAfterAttempt(int transmitAttempts) {
        int shifts = transmitAttempts - 1;
        if (shifts >= 63 || initialRetryDelayMs > (Long.MAX_VALUE >> shifts)) {
            return Long.MAX_VALUE;
        }
        return initialRetryDelayMs << shifts;
    }
}
