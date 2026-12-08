set -euo pipefail

mkdir -p out
javac --release 17 -d out $(find src tests -name "*.java")
java -cp out g01.rolc.RolCTests --case CS166
