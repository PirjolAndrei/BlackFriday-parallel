# Tema 1 APD 2026

Manager de comenzi de Black Friday in Java.

Puneti sursele `.java` (fara pachete) si `Makefile`-ul vostru in `src/`, apoi rulati checkerul (este nevoie de Docker):

```
./local.sh checker
```

- `checker/input/input_0` … `input_9`: testele (`orders.txt`, `order_products.txt`);
- `checker/output/output_0` … `output_9`: rezultatele de referinta (`orders_out.txt` si `order_products_out.txt` sortate, `stats_out.txt`, `raport_out.txt`);
- `checker/sample_data`: exemplele din enunt.

## Checker

Checkerul (`checker/checker.sh`) face urmatorii pasi:

1. compileaza tema o singura data, cu `make clean` si `make build`, in `src/`; daca `make build` esueaza sau nu se creeaza `Tema1.class`, afiseaza eroarea de compilare si scorul 0/80, apoi se opreste, fara sa ruleze vreun test;
2. pentru fiecare dintre cele 10 teste, ruleaza `java Tema1 input/input_i P`, cu o limita de 60 de secunde;
3. daca programul depaseste limita de timp (posibil deadlock) sau se termina cu eroare (cod de iesire diferit de 0), testul primeste 0 puncte, iar rezultatele lui nu se mai verifica;
4. altfel, verifica ordinea valurilor (EXPRESS, apoi STANDARD, apoi ECONOMY) in `orders_out.txt` si `order_products_out.txt`, asa cum au fost scrise, apoi le sorteaza si le compara cu referinta;
5. compara exact, linie cu linie, `stats_out.txt` si `raport_out.txt` cu referinta.

Punctaj: 10 teste x 4 subteste x 2p = 80p.
