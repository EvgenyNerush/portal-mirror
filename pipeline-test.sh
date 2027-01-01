#!/usr/bin/env bash
# Testing the pipeline:
# 1) Portal TOML config generation
# 2) From TOML, generation of JSON (xray) and YAML (mihomo) configs for server and client
# 3) Test them with xray and mihomo commands

set -euo pipefail

for p in scala-cli xray mihomo openssl; do
    if ! command -v $p >/dev/null 2>&1; then
        echo "Ошибка: команда $p не найдена!"; exit 1
    fi
done

tmp_dir="$(mktemp -d "pipeline-test-dir-XXXXXX")"


echo -e "\n**** 1) Генерирую TOMLы ****"

printf 'xray\nexample.com\n443\n\nexample.com\nn\n2\n' \
  | scala-cli run apps/init.scala -- --xhttp $tmp_dir/portal-xhttp.toml
printf 'xray\nexample.com\n443\n2.example.com\nexample.com\ny\n2\n' \
  | scala-cli run apps/init.scala -- --xhttp $tmp_dir/portal-xhttp-rproxy.toml
printf 'mieru\n1.2.3.4\n19132-19999\n2\n' \
  | scala-cli run apps/init.scala -- --mieru $tmp_dir/portal-mieru.toml


echo -e "\n**** 2) TOML -> JSON (xray) / YAML (mihomo), server & client ****"

scala-cli run apps/convert.scala -- --server $tmp_dir/portal-xhttp.toml $tmp_dir/xray-server.json
scala-cli run apps/convert.scala -- --client $tmp_dir/portal-xhttp.toml $tmp_dir/xray-client.json
scala-cli run apps/convert.scala -- --server $tmp_dir/portal-mieru.toml $tmp_dir/mihomo-server.yaml
scala-cli run apps/convert.scala -- --client $tmp_dir/portal-mieru.toml $tmp_dir/mihomo-client.yaml

# достаём первый id из [[rproxyUsers]]
rproxy_id="$(awk '
    /^\[\[rproxyUsers\]\]/ { in_user = 1; next }
    /^\[/                  { in_user = 0 }
    in_user && /^id/       { gsub(/"/, "", $3); print $3; exit }
' "$tmp_dir/portal-xhttp-rproxy.toml")"
if [[ -z "$rproxy_id" ]]; then
    echo "ERROR: ошибка в конфигурации - не нашёл id rproxy-пользователя в $tmp_dir/portal-xhttp-rproxy.toml" >&2
else
    scala-cli run apps/convert.scala -- --server $tmp_dir/portal-xhttp-rproxy.toml $tmp_dir/xray-rproxy-server.json
    scala-cli run apps/convert.scala -- --client $tmp_dir/portal-xhttp-rproxy.toml $tmp_dir/xray-rproxy-client.json
    scala-cli run apps/convert.scala -- --user "$rproxy_id" $tmp_dir/portal-xhttp-rproxy.toml $tmp_dir/xray-rproxy.json
fi


echo -e "\n**** 3) Тестирую конфиги ****"

# если файл отсутствует, mihomo -t -f может выдать статус OK, поэтому сначала проверяем наличие файлов
for f in xray-server.json xray-client.json mihomo-server.yaml mihomo-client.yaml \
         xray-rproxy-server.json xray-rproxy-client.json xray-rproxy.json; do
  if [[ ! -f "$tmp_dir/$f" ]]; then
    echo "Ошибка, не найден файл: $f" >&2
    exit 1
  fi
done

if echo "xray-server" && xray -test -c $tmp_dir/xray-server.json \
&& echo "xray-client" && xray -test -c $tmp_dir/xray-client.json; then
    rm $tmp_dir/portal-xhttp.toml $tmp_dir/xray-server.json $tmp_dir/xray-client.json
fi

if echo "xray-rproxy-server" && xray -test -c $tmp_dir/xray-rproxy-server.json \
&& echo "xray-rproxy-client" && xray -test -c $tmp_dir/xray-rproxy-client.json \
&& echo "xray-rproxy" && xray -test -c $tmp_dir/xray-rproxy.json; then
    rm $tmp_dir/portal-xhttp-rproxy.toml $tmp_dir/xray-rproxy-server.json $tmp_dir/xray-rproxy-client.json $tmp_dir/xray-rproxy.json
fi

if echo "mihomo-server" && mihomo -t -f $tmp_dir/mihomo-server.yaml \
&& echo "mihomo-client" && mihomo -t -f $tmp_dir/mihomo-client.yaml; then
    rm $tmp_dir/portal-mieru.toml $tmp_dir/mihomo-server.yaml $tmp_dir/mihomo-client.yaml
fi

# проверяем, что директория пустая
shopt -s nullglob dotglob
files=("$tmp_dir"/*)
shopt -u nullglob dotglob
if ((${#files[@]} == 0)); then
    rm -r $tmp_dir
    echo -e "\nOK: Тест завершен успешно!"
else
    echo -e "\nERROR: Тест завершен с ошибкой, проверьте файлы в $tmp_dir"
fi
