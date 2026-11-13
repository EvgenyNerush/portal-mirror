#!/usr/bin/env bash

set -euo pipefail

LOG_FILE="install-mirror-udp.log"
{
    cat <<EOF

****************************
Этот скрипт для Rocky/Debian поможет тебе настроить зеркало для UDP трафика.
Подробности (TODO): https://git.sr.ht/~atom4peace/portal/tree/trunk/item/Readme.md

Если что-то пойдёт не так, все последние сообщения ищи в логе: install-mirror-udp.log

Схема: сервер имеет два адреса (могут совпадать),
IP1 для приема данных пользователя, которые затем уходят
с адреса IP2 на целевой сервер, определяемый IP-адресом ADDRESS.
Правило применяется только для заданного диапазона портов - PORT_RANGE.
EOF

    if [[ "$EUID" -ne 0 ]]; then
        echo "Ошибка: Скрипт должен запускаться от имени root или с sudo."
        exit 1
    fi

    echo ""
    echo "Введите IP1 (входящий адрес);"
    echo "  по умолчанию (Enter) слушаем все IP4 интерфейсы,"
    echo "  то есть по умолчанию IP1=0.0.0.0:"
    read -r ip1
    if [[ -z "${ip1}" ]]; then ip1="0.0.0.0"; fi

    echo "Введите IP2 (исходящий адрес, IP вашего сервера):"
    read -r ip2
    if [[ -z "${ip2}" ]]; then echo "Ошибка: IP2 не может быть пустым."; exit 1; fi

    echo "Введите IP адрес целевого сервера (ADDRESS):"
    read -r address
    if [[ -z "${address}" ]]; then echo "Ошибка: ADDRESS не может быть пустым."; exit 1; fi

    echo "Введите диапазон портов, например 19132-19999:"
    read -r port_range
    if [[ -z "${port_range}" ]]; then echo "Ошибка: PORT_RANGE не может быть пустым."; exit 1; fi
    port1="${port_range%%-*}"
    port2="${port_range##*-}"

    # Определение системы
    if command -v apt >/dev/null; then
        pkg_mgr="apt"
        conf="/etc/nftables.conf"
        if command -v ufw >/dev/null; then
            if [[ "$ip1" == "0.0.0.0" ]]; then
                ufw allow "${port1}:${port2}/udp"
            else
                ufw allow to "$ip1" port "${port1}:${port2}" proto udp
            fi
        fi
    elif command -v microdnf >/dev/null || command -v dnf >/dev/null; then
        if command -v microdnf >/dev/null; then
            pkg_mgr="microdnf"
        else
            echo "Предупреждение: microdnf не найден. Использую dnf (требует больше RAM)."
            sleep 1
            pkg_mgr="dnf"
        fi
        conf="/etc/sysconfig/nftables.conf"
        if command -v firewall-cmd >/dev/null; then
            if [[ "$ip1" == "0.0.0.0" ]]; then
                firewall-cmd --permanent --add-port="${port1}-${port2}/udp" && firewall-cmd --reload || echo "Правила файрвола не изменены."
            else
                firewall-cmd --permanent --add-rich-rule="rule family=\"ipv4\" destination address=\"$ip1\" port port=\"${port_range}\" protocol=\"udp\" accept" && firewall-cmd --reload || echo "Правила файрвола не изменены."
            fi
        fi
    else
        echo "Ошибка: Не найдено подходящего менеджера пакетов (apt или dnf)."
        exit 1
    fi

    echo "Установка зависимостей..."
    $pkg_mgr update -y
    $pkg_mgr install -y nftables

    if [[ "$(sysctl -n net.ipv4.ip_forward)" != "1" ]]; then
        sysctl -w net.ipv4.ip_forward=1
        echo 'net.ipv4.ip_forward = 1' > /etc/sysctl.d/99-mirror-udp.conf
    fi

    marker="MIRROR-UDP-${port1}-${port2}-${address}"

    if grep -q "$marker" "$conf"; then
        echo "Правило уже присутствует в ${conf}!"
    else
        dst_filter=""
        if [[ "$ip1" != "0.0.0.0" ]]; then
            dst_filter="ip daddr $ip1"
        fi
        cat >> "$conf" <<EOF
# $marker
table ip mirror_udp {
    chain prerouting {
        type nat hook prerouting priority -100;
        $dst_filter udp dport $port1-$port2 dnat to $address
    }
    chain postrouting {
        type nat hook postrouting priority 100;
        ip daddr $address udp dport $port1-$port2 snat to $ip2
    }
}
EOF

        systemctl enable nftables

        echo "Перезагрузка nftable..."
        if systemctl restart nftables; then
            echo "Установка успешно завершена!"
            echo "Проверка: sudo nft list table ip mirror_udp"
        else
            echo "Ошибка: nftables не удалось перезапустить!"
            echo "  Проверь $conf и перезапусти вручную: sudo systemctl restart nftables"
            exit 1
        fi

    fi

} | tee "$LOG_FILE"
