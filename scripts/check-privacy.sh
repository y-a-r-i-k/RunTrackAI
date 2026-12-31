#!/usr/bin/env bash
# Ищет секреты и личные данные во всей истории текущей ветки.
# Запуск перед push: bash scripts/check-privacy.sh (нужен gitleaks: https://github.com/gitleaks/gitleaks)
# Найденное не печатаем целиком: журнал сборки открытого репозитория виден всем.
set -euo pipefail
cd "$(dirname "$0")/.."
failed=0

# -m: показать и правки, сделанные при разрешении конфликтов в merge-коммитах
gitleaks git --log-opts="-m HEAD" --no-banner --redact --verbose . || failed=1

# В описания тоже попадают адреса и ключи. PR_TEXT задаёт GitHub, локально он пустой
{ git log --format=%B; echo "${PR_TEXT:-}"; } | gitleaks stdin --no-banner --redact --verbose || failed=1

# Почта автора видна в каждом коммите
authors=$(git log --format='%h %ae%n%h %ce' |
    grep -vE ' (noreply@(anthropic|github)\.com|[^ ]+@users\.noreply\.github\.com)$' | cut -d' ' -f1 | sort -u || true)
if [[ -n "$authors" ]]; then
    echo "В этих коммитах видна личная почта автора:"
    echo "$authors"
    failed=1
fi

# Внутрь двоичных файлов gitleaks не смотрит, а в записи пробежки есть адрес дома и номер часов.
# Поэтому разрешены только три файла FIT, созданные для тестов программой
files=$(git ls-files | grep -iE '(^|/)(\.env|local\.properties|cookies\.txt)$|\.(gpx|fit|jks|keystore|p12|pem)$' |
    grep -vE '^server/src/test/resources/fit/(run|cycling|treadmill)\.fit$' || true)
if [[ -n "$files" ]]; then
    echo "Этим файлам не место в репозитории:"
    echo "$files"
    failed=1
fi

[[ $failed == 0 ]] && echo "Секретов и личных данных не найдено"
exit $failed
