# Pràctica 3: Impressores 3D (Prac 3 Equip 9)

Projecte de l'assignatura de Programació (Curs 2026-2027).

## 👥 Integrants de l'equip
*   **Director (PSI):** Pau Gall
*   **Programadores:**
    *   Aesha Naz Mahmood
    *   Cèlia Borràs Castilla
    *   Paula Bendicho Caballero
    *   María Paula López Medina

## 📝 Descripció
Aplicació per gestionar un taller de fabricació digital (impressores 3D de filament, de resina i talladores làser). El projecte inclou una versió per consola i una versió amb interfície gràfica (SWING), persistència en fitxers de text i serialitzats, i un joc de proves unitàries.

## 📂 Estructura del projecte
*   *(Aquest apartat s'anirà actualitzant a mesura que definim les classes)*

## Control d'excepcions
`TreballNoValidException` - `Treball` / `LlistaTreball` - Codi buit o duplicat, maquina/usuari/data nuls, durada o material negatius, incompatibilitat de material amb la màquina, superació de límits (24h filament, 12h resina, 2h laser, capacitat del tanc) o usuari que ja ha assolit el maxim de treballs pendents (2, 5 o 3)
`OperacioTreballNoPermesaException` - `Treball` / `LlistaTreball` - Intentar cancel·lar un treball que no esta 'pendent', iniciar un treball quan la màquina ja en té un 'en curs' o no en te cap de pendent, finalitzar un treball que no està 'en curs', o posar una data de finalitzacio anterior a la de sol·licitud
`ValorInexistent` - `extras.Data` - Creacio o calcul amb dates o hores fora de rang
`UsuariNoValidException` - `Usuari` / `Estudiant` / `Investigador` / `Empresa` / `LlistaUsuaris` - Àlies, nom, correu o atributs específics nuls o buits, any d'inici dels estudis no positiu