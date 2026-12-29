#!/usr/bin/env bash
# Pass or fail check for a JMeter results file
#
# Rules:
#   1. p95 response time must be under the limit (default 200 ms)
#   2. Error rate must be under the limit (default 1 percent)
#   3. Exit code 0 means PASS, 1 means FAIL, 2 means no results to check
#
# Run:  bash perf/check.sh <results.jtl> [p95 limit in ms] [error limit in percent]

# STEP 1: read the inputs, using the default limits if none are given
file="${1:-}"
p95_limit="${2:-200}"
error_limit="${3:-1}"

# STEP 2: stop early if the results file is missing
if [ ! -f "$file" ]; then echo "No results file found: $file"; exit 2; fi

# STEP 3: count the requests (result rows start with a number, the header row does not)
total=$(grep -c '^[0-9]' "$file")
if [ "$total" -eq 0 ]; then echo "The results file has no requests: $file"; exit 2; fi

# STEP 4: count the failed requests (JMeter writes false in the success column)
failed=$(grep '^[0-9]' "$file" | grep -c ',false,')

# STEP 5: find p95 (sort the response times, column 2, and take the value 95 percent of the way down)
p95=$(grep '^[0-9]' "$file" | cut -d, -f2 | sort -n | awk '{t[NR]=$1} END {i=int(NR*0.95); if (i<1) i=1; print t[i]}')

# STEP 6: work out the error rate as a percentage
error_rate=$(awk -v f="$failed" -v t="$total" 'BEGIN {printf "%.2f", f*100/t}')

# STEP 7: show the numbers next to their limits
echo "File:       $file"
echo "Requests:   $total"
echo "p95:        $p95 ms   (limit: under $p95_limit ms)"
echo "Error rate: $error_rate %   (limit: under $error_limit %)"

# STEP 8: apply rules 1 and 2, then report PASS or FAIL through the exit code
if awk -v p="$p95" -v pl="$p95_limit" -v f="$failed" -v t="$total" -v el="$error_limit" 'BEGIN {exit !(p<pl && f*100/t<el)}'; then echo "Result:     PASS"; exit 0; fi
echo "Result:     FAIL"
exit 1
