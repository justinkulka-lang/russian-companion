# Personal edition lessons

- Write lessons in `src/unit-NN.md`. An apostrophe right after a Cyrillic vowel marks stress (`кни'га`).
- Build: `python3 -I personal/build_lessons.py` writes `app/src/main/assets/lessons/`.
- Check: download https://github.com/Badestrand/russian-dictionary (nouns.csv, verbs.csv, adjectives.csv, others.csv; OpenRussian data, CC BY-SA 4.0) into a folder, then
  `python3 -I personal/check_russian.py <folder> app/src/main/assets/lessons/*.md`. Every Cyrillic word must be a known form; marked stress must match.
- `known_words.txt` lists hand-checked words the lists lack (names, pronoun and number forms).
- After any change under app/src/main, refresh `sourceDigest` in release/acceptance/candidate.json.
