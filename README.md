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
*   src/
├── app/                  Aplicació de consola i menú principal
├── data                  Fitxers de dades d'entrada i sortida
├── dades/                Classes de domini: Maquina, Usuari, Treball i filles
├── enumeracions/         DiaSetmana
├── excepcions/           Excepcions pròpies del projecte
├── extras/               Classe Data
├── fitxers/              Lectura i escriptura de fitxers de dades
├── llistes/              Llistes pròpies: LlistaMaquines, LlistaUsuaris, LlistaTreballs
├── interficiegrafica/    Interfície gràfica SWING
└── tests/                Proves unitàries i GeneradorDades

## Control d'excepcions
`TreballNoValidException` - `Treball` / `LlistaTreballs` - Codi buit o duplicat, maquina/usuari/data nuls, durada o material negatius, incompatibilitat de material amb la màquina, superació de límits (24h filament, 12h resina, 2h laser, capacitat del tanc) o usuari que ja ha assolit el maxim de treballs pendents (2, 5 o 3)
`MaquinaNoValidException` - `Maquina` / `LlistaMaquines` - Codi zero, negatiu o duplicat, model o laboratori buits/nuls, consum o capacitat del tanc negatius o nuls (en resina), superació de la capacitat del tanc o màquina no trobada a la llista.
`UsuariNoValidException` - `Usuari` / `LlistaUsuaris` - Identificador o nom buit/nul o duplicat, dades d'accés o perfil no vàlids, màxim de treballs pendents assolit o usuari no trobat a la llista.
`OperacioTreballNoPermesaException` - `Treball` / `LlistaTreball` - Intentar cancel·lar un treball que no esta 'pendent', iniciar un treball quan la màquina ja en té un 'en curs' o no en te cap de pendent, finalitzar un treball que no està 'en curs', o posar una data de finalitzacio anterior a la de sol·licitud
`ValorInexistent` - `extras.Data` - Creacio o calcul amb dates o hores fora de rang
`UsuariNoValidException` - `Usuari` / `Estudiant` / `Investigador` / `Empresa` / `LlistaUsuaris` - Àlies, nom, correu o atributs específics nuls o buits, any d'inici dels estudis no positiu