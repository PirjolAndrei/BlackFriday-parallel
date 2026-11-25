#!/bin/bash

correct=0
TIMEOUT=60
POINTS=2

# afiseaza scorul final
function show_score {
	echo ""
	echo "Total: $correct/80"
}

# verifica ordinea valurilor in fisierul nesortat (parametri: orders.txt fisier_obtinut):
# toate liniile EXPRESS inaintea celor STANDARD, iar acestea inaintea celor ECONOMY
function waves_ok {
	awk -F, 'NR == FNR { rank[$1] = ($3 == "EXPRESS" ? 0 : ($3 == "STANDARD" ? 1 : 2)); next }
	         { w = rank[$1]; if (w < last) bad = 1; last = w }
	         END { exit bad }' "$1" "$2"
}

# subtest pentru orders_out / order_products_out (parametri: referinta obtinut orders.txt)
function compare_waves {
	if [ ! -f "$2" ]
	then
		echo "W: Lipseste fisierul $2"
	elif ! waves_ok "$3" "$2"
	then
		echo "W: Valurile nu sunt in ordine in $2 (EXPRESS, apoi STANDARD, apoi ECONOMY)"
	elif ! diff -q "$1" <(LC_ALL=C sort "$2") > /dev/null
	then
		echo "W: Exista diferente intre fisierul $1 si fisierul $2 (sortat)"
	else
		correct=$((correct+POINTS))
		echo "OK: $2"
	fi
}

# subtest pentru stats_out / raport_out, comparate exact (parametri: referinta obtinut)
function compare_exact {
	if [ -f "$2" ] && diff -q "$1" "$2" > /dev/null
	then
		correct=$((correct+POINTS))
		echo "OK: $2"
	else
		echo "W: Exista diferente intre fisierul $1 si fisierul $2"
	fi
}

echo "VMCHECKER_TRACE_CLEANUP"
date

# se compileaza tema
cd ../src
make clean &> /dev/null
make build &> build.txt
build_status=$?

# tema nu se testeaza daca make build esueaza
if [ $build_status != 0 ] || [ ! -f Tema1.class ]
then
	echo "E: Nu s-a putut compila tema"
	cat build.txt
	show_score
	rm -rf build.txt
	exit
fi

rm -rf build.txt

mv *.class ../checker
cd ../checker

OUTPUTS="orders_out.txt order_products_out.txt stats_out.txt raport_out.txt"
no_threads=("2" "4" "4" "8" "8" "12" "16" "18" "20" "24")
for i in `seq 0 9`
do
	echo ""
	echo "======== Testul ${i} (P = ${no_threads[$i]}) ========"
	echo ""
	rm -f $OUTPUTS

	timeout ${TIMEOUT} java Tema1 input/input_${i} ${no_threads[$i]} &> /dev/null
	status=$?

	# la timeout sau eroare, testul primeste 0 puncte si rezultatele nu se mai verifica
	if [ $status == 124 ]
	then
		echo "E: Timeout (${TIMEOUT}s), posibil deadlock - 0 puncte pe acest test"
	elif [ $status != 0 ]
	then
		echo "E: Programul s-a terminat cu eroare (cod ${status}) - 0 puncte pe acest test"
	else
		compare_waves output/output_${i}/orders_out.txt orders_out.txt input/input_${i}/orders.txt
		compare_waves output/output_${i}/order_products_out.txt order_products_out.txt input/input_${i}/orders.txt
		compare_exact output/output_${i}/stats_out.txt stats_out.txt
		compare_exact output/output_${i}/raport_out.txt raport_out.txt
	fi

	echo ""
	echo "=========================="
done

rm -f *.class $OUTPUTS

show_score
