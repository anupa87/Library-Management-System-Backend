#!/usr/bin/env bash
# Adds demo categories, authors and books through the API, signed in as the admin from .env.
# Usage: ./scripts/seed-demo-data.sh   (with the API running on localhost:8080)
# Cover images are served by the frontend from public/covers.
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; . ./.env; set +a

API="${API_URL:-http://localhost:8080/api/v1}"
TOKEN=$(curl -sf -X POST "$API/login" -H 'Content-Type: application/json' \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}" | sed -E 's/.*"token":"([^"]+)".*/\1/')

post() {
  curl -sf -X POST "$API/$1" -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d "$2"
}
id_of() { sed -E "s/.*\"$1\":\"([^\"]+)\".*/\1/"; }

classic=$(post categories '{"name":"Classic"}' | id_of categoryId)
gothic=$(post categories '{"name":"Gothic"}' | id_of categoryId)
modernist=$(post categories '{"name":"Modernist"}' | id_of categoryId)

author() { post authors "{\"fullName\":\"$1\",\"email\":\"$2\"}" | id_of authorId; }
austen=$(author "Jane Austen" "austen@example.com")
shelley=$(author "Mary Shelley" "shelley@example.com")
bronte=$(author "Charlotte Brontë" "bronte@example.com")
eliot=$(author "George Eliot" "eliot@example.com")
woolf=$(author "Virginia Woolf" "woolf@example.com")
alcott=$(author "Louisa May Alcott" "alcott@example.com")

book() { # title, cover, category, author, publisher, date, description
  post books "{\"title\":\"$1\",\"imageURL\":\"/covers/$2.svg\",\"categoryId\":\"$3\",\"authorId\":\"$4\",\"publisher\":\"$5\",\"publishedDate\":\"$6\",\"description\":\"$7\"}" > /dev/null
  echo "Added $1"
}
book "Pride and Prejudice" pride-and-prejudice "$classic" "$austen" "T. Egerton" 1813-01-28 "Elizabeth Bennet and Mr Darcy misjudge each other in Regency England."
book "Frankenstein" frankenstein "$gothic" "$shelley" "Lackington" 1818-01-01 "A young scientist creates a living being and must face what he has made."
book "Jane Eyre" jane-eyre "$gothic" "$bronte" "Smith, Elder & Co." 1847-10-19 "An orphaned governess finds independence and love at Thornfield Hall."
book "Middlemarch" middlemarch "$classic" "$eliot" "Blackwood" 1871-12-01 "The lives and ambitions of a provincial English town."
book "Mrs Dalloway" mrs-dalloway "$modernist" "$woolf" "Hogarth Press" 1925-05-14 "One June day in London as Clarissa Dalloway prepares for a party."
book "Little Women" little-women "$classic" "$alcott" "Roberts Brothers" 1868-09-30 "Four March sisters grow up during and after the American Civil War."
