#!/usr/bin/env bash
#
# Library Management System — curl playground (prints every response).
# Start the app:  ./gradlew bootRun
#
# Environment:
#   BASE   — default http://localhost:8080
#   PAUSE  — seconds to sleep between major use-case blocks only (default 10)
#
# Example:  PAUSE=5 ./scripts/run-all-api-tests.sh

BASE="${BASE:-http://localhost:8080}"
PAUSE="${PAUSE:-10}"
JSON=(-H "Content-Type: application/json" -H "Accept: application/json")

between_use_cases() {
	echo ""
	echo "...... pausing ${PAUSE}s before next use case ......"
	sleep "$PAUSE"
}

run() {
	echo
	echo "================================================================================"
	echo ">>> $*"
	echo "--------------------------------------------------------------------------------"
	# shellcheck disable=SC2145
	curl -sS -i "$@"
}

echo "Base URL: $BASE  |  pause only between use-case sections: ${PAUSE}s"
echo "(Restart the app for a clean in-memory store if you want predictable ids 1..100.)"

echo "
############################
# BOOKS — seed ~100 titles (loop)
############################
"
for i in $(seq 1 100); do
	isbn=$(printf "978900000%04d" "$i")
	year=$((2000 + (i % 15)))
	author="Author $((i % 12))"
	status="AVAILABLE"
	if ((i % 4 == 0)); then
		status="BORROWED"
	fi
	echo
	echo "--------------------------------------------------------------------------------"
	echo ">>> POST /books  (loop $i/100)  title=Catalog Book $i  status=$status"
	echo "--------------------------------------------------------------------------------"
	curl -sS -i -X POST "$BASE/books" "${JSON[@]}" -d "{\"title\":\"Catalog Book ${i}\",\"author\":\"${author}\",\"isbn\":\"${isbn}\",\"publishedYear\":${year},\"availabilityStatus\":\"${status}\"}"
done

between_use_cases

echo "
############################
# LIST & PAGINATION
############################
"
run -X GET "$BASE/books?page=0&size=8"
run -X GET "$BASE/books?page=1&size=8"
run -X GET "$BASE/books?page=0&size=10&author=Author%205"
run -X GET "$BASE/books?page=0&size=5&publishedYear=2005"

between_use_cases

echo "
############################
# SEARCH
############################
"
run -X GET "$BASE/books/search?title=Catalog"
run -X GET "$BASE/books/search?author=Author%202"
run -X GET "$BASE/books/search?title=Book%2050&author=Author"

between_use_cases

echo "
############################
# GET ONE BOOK
############################
"
run -X GET "$BASE/books/1"
run -X GET "$BASE/books/50"
run -X GET "$BASE/books/100"

between_use_cases

echo "
############################
# WISHLIST (opaque userId; book must exist)
############################
"
run -X POST "$BASE/books/50/wishlist" "${JSON[@]}" -d '{"userId":7}'
run -X POST "$BASE/books/51/wishlist" "${JSON[@]}" -d '{"userId":1}'
run -X POST "$BASE/books/52/wishlist" "${JSON[@]}" -d '{"userId":99}'
run -X POST "$BASE/books/50/wishlist" "${JSON[@]}" -d '{"userId":99}'
run -X POST "$BASE/books/999/wishlist" "${JSON[@]}" -d '{"userId":7}'
run -X POST "$BASE/books/50/wishlist" "${JSON[@]}" -d '{"userId":999}'

between_use_cases

echo "
############################
# PATCH AVAILABILITY (watch bootRun log for async wishlist after BORROWED -> AVAILABLE)
############################
"
run -X PATCH "$BASE/books/50/availability" "${JSON[@]}" -d '{"availabilityStatus":"BORROWED"}'
run -X PATCH "$BASE/books/50/availability" "${JSON[@]}" -d '{"availabilityStatus":"AVAILABLE"}'
run -X PATCH "$BASE/books/1/availability" "${JSON[@]}" -d '{"availabilityStatus":"BORROWED"}'

between_use_cases

echo "
############################
# FULL PUT UPDATE
############################
"
run -X PUT "$BASE/books/3" "${JSON[@]}" -d '{
  "title":"Catalog Book 3 (revised)",
  "author":"Author 99",
  "isbn":"9789000000003",
  "publishedYear":2012,
  "availabilityStatus":"AVAILABLE"
}'

between_use_cases

echo "
############################
# DUPLICATE ISBN (expect 409 body in output)
############################
"
run -X POST "$BASE/books" "${JSON[@]}" -d '{
  "title":"Should fail duplicate",
  "author":"X",
  "isbn":"9789000000003",
  "publishedYear":2015,
  "availabilityStatus":"AVAILABLE"
}'

between_use_cases

echo "
############################
# SOFT DELETE + AUDIT LIST
############################
"
run -X DELETE "$BASE/books/5"
run -X DELETE "$BASE/books/10"
run -X DELETE "$BASE/books/15"
run -X GET "$BASE/books/deleted"
run -X GET "$BASE/books/5"

between_use_cases

echo "
############################
# INVALID JSON (expect 400)
############################
"
run -X POST "$BASE/books" "${JSON[@]}" -d '{broken'

echo "
############################
# DONE
############################
"
