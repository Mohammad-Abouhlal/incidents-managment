# Benutzer (Demo-Daten)

Alle Benutzer werden per Liquibase (`008-demo-users-oracle.sql`) angelegt. **Passwort fuer alle: `Passw0rd!`**

Anmeldung mit Benutzername oder E-Mail. Rollen:

- **Administrator**: legt Benutzer an und verwaltet sie, nur innerhalb der eigenen Abteilung; CSV-Import.
- **Fuehrungskraft**: sieht Abwesenheiten (Urlaub, Krankmeldung) ihrer direkten Mitarbeiter und genehmigt Urlaub.
- **Mitarbeiter**: Zeiterfassung, Urlaub beantragen, Krankmeldung, Schadenfaelle der eigenen Abteilung.

## Abteilung 1 - Schadenregulierung KFZ (Queue QUEUE_AB_1)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| lena.hartmann | Lena Hartmann | Fuehrungskraft | lena.hartmann@versicherung-demo.de |
| michael.kaiser | Michael Kaiser | Administrator | michael.kaiser@versicherung-demo.de |
| sandra.busch | Sandra Busch | Mitarbeiter | sandra.busch@versicherung-demo.de |
| sebastian.beck | Sebastian Beck | Mitarbeiter | sebastian.beck@versicherung-demo.de |
| annette.berger | Annette Berger | Mitarbeiter | annette.berger@versicherung-demo.de |

## Abteilung 2 - KFZ-Haftpflicht (Queue QUEUE_AB_2)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| stephan.moeller | Stephan Moeller | Fuehrungskraft | stephan.moeller@versicherung-demo.de |
| sabine.arnold | Sabine Arnold | Administrator | sabine.arnold@versicherung-demo.de |
| christian.maier | Christian Maier | Mitarbeiter | christian.maier@versicherung-demo.de |
| claudia.keller | Claudia Keller | Mitarbeiter | claudia.keller@versicherung-demo.de |
| jens.friedrich | Jens Friedrich | Mitarbeiter | jens.friedrich@versicherung-demo.de |

## Abteilung 3 - KFZ-Kasko (Queue QUEUE_AB_3)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| carolin.albrecht | Carolin Albrecht | Fuehrungskraft | carolin.albrecht@versicherung-demo.de |
| bernd.lehmann | Bernd Lehmann | Administrator | bernd.lehmann@versicherung-demo.de |
| julia.fuchs | Julia Fuchs | Mitarbeiter | julia.fuchs@versicherung-demo.de |
| andreas.bauer | Andreas Bauer | Mitarbeiter | andreas.bauer@versicherung-demo.de |
| monika.ziegler | Monika Ziegler | Mitarbeiter | monika.ziegler@versicherung-demo.de |

## Abteilung 4 - Hausrat und Wohngebaeude (Queue QUEUE_AB_4)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| oliver.winkler | Oliver Winkler | Fuehrungskraft | oliver.winkler@versicherung-demo.de |
| franziska.scholz | Franziska Scholz | Administrator | franziska.scholz@versicherung-demo.de |
| philipp.pohl | Philipp Pohl | Mitarbeiter | philipp.pohl@versicherung-demo.de |
| katharina.stein | Katharina Stein | Mitarbeiter | katharina.stein@versicherung-demo.de |
| daniel.brandt | Daniel Brandt | Mitarbeiter | daniel.brandt@versicherung-demo.de |

## Abteilung 5 - Privathaftpflicht (Queue QUEUE_AB_5)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| heike.engel | Heike Engel | Fuehrungskraft | heike.engel@versicherung-demo.de |
| patrick.haas | Patrick Haas | Administrator | patrick.haas@versicherung-demo.de |
| verena.schaefer | Verena Schaefer | Mitarbeiter | verena.schaefer@versicherung-demo.de |
| markus.peters | Markus Peters | Mitarbeiter | markus.peters@versicherung-demo.de |
| anja.lorenz | Anja Lorenz | Mitarbeiter | anja.lorenz@versicherung-demo.de |

## Abteilung 6 - Rechtsschutz (Queue QUEUE_AB_6)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| matthias.kraus | Matthias Kraus | Fuehrungskraft | matthias.kraus@versicherung-demo.de |
| birgit.lange | Birgit Lange | Administrator | birgit.lange@versicherung-demo.de |
| dirk.graf | Dirk Graf | Mitarbeiter | dirk.graf@versicherung-demo.de |
| jana.sommer | Jana Sommer | Mitarbeiter | jana.sommer@versicherung-demo.de |
| thomas.franke | Thomas Franke | Mitarbeiter | thomas.franke@versicherung-demo.de |

## Abteilung 7 - Unfallversicherung (Queue QUEUE_AB_7)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| nicole.huber | Nicole Huber | Fuehrungskraft | nicole.huber@versicherung-demo.de |
| tobias.horn | Tobias Horn | Administrator | tobias.horn@versicherung-demo.de |
| martina.voigt | Martina Voigt | Mitarbeiter | martina.voigt@versicherung-demo.de |
| rainer.vogel | Rainer Vogel | Mitarbeiter | rainer.vogel@versicherung-demo.de |
| melanie.jung | Melanie Jung | Mitarbeiter | melanie.jung@versicherung-demo.de |

## Abteilung 8 - Lebensversicherung (Queue QUEUE_AB_8)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| stefan.ludwig | Stefan Ludwig | Fuehrungskraft | stefan.ludwig@versicherung-demo.de |
| petra.thiel | Petra Thiel | Administrator | petra.thiel@versicherung-demo.de |
| florian.roth | Florian Roth | Mitarbeiter | florian.roth@versicherung-demo.de |
| susanne.vogt | Susanne Vogt | Mitarbeiter | susanne.vogt@versicherung-demo.de |
| holger.seidel | Holger Seidel | Mitarbeiter | holger.seidel@versicherung-demo.de |

## Abteilung 9 - Krankenversicherung (Queue QUEUE_AB_9)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| lena.vogel | Lena Vogel | Fuehrungskraft | lena.vogel@versicherung-demo.de |
| michael.jung | Michael Jung | Administrator | michael.jung@versicherung-demo.de |
| sandra.ludwig | Sandra Ludwig | Mitarbeiter | sandra.ludwig@versicherung-demo.de |
| sebastian.thiel | Sebastian Thiel | Mitarbeiter | sebastian.thiel@versicherung-demo.de |
| annette.roth | Annette Roth | Mitarbeiter | annette.roth@versicherung-demo.de |

## Abteilung 10 - Betriebliche Altersvorsorge (Queue QUEUE_AB_10)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| stephan.vogt | Stephan Vogt | Fuehrungskraft | stephan.vogt@versicherung-demo.de |
| sabine.seidel | Sabine Seidel | Administrator | sabine.seidel@versicherung-demo.de |
| christian.hartmann | Christian Hartmann | Mitarbeiter | christian.hartmann@versicherung-demo.de |
| claudia.kaiser | Claudia Kaiser | Mitarbeiter | claudia.kaiser@versicherung-demo.de |
| jens.busch | Jens Busch | Mitarbeiter | jens.busch@versicherung-demo.de |

## Abteilung 11 - Gewerbeversicherung (Queue QUEUE_AB_11)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| carolin.beck | Carolin Beck | Fuehrungskraft | carolin.beck@versicherung-demo.de |
| bernd.berger | Bernd Berger | Administrator | bernd.berger@versicherung-demo.de |
| julia.moeller | Julia Moeller | Mitarbeiter | julia.moeller@versicherung-demo.de |
| andreas.arnold | Andreas Arnold | Mitarbeiter | andreas.arnold@versicherung-demo.de |
| monika.maier | Monika Maier | Mitarbeiter | monika.maier@versicherung-demo.de |

## Abteilung 12 - Vertragsverwaltung (Queue QUEUE_AB_12)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| oliver.keller | Oliver Keller | Fuehrungskraft | oliver.keller@versicherung-demo.de |
| franziska.friedrich | Franziska Friedrich | Administrator | franziska.friedrich@versicherung-demo.de |
| philipp.albrecht | Philipp Albrecht | Mitarbeiter | philipp.albrecht@versicherung-demo.de |
| katharina.lehmann | Katharina Lehmann | Mitarbeiter | katharina.lehmann@versicherung-demo.de |
| daniel.fuchs | Daniel Fuchs | Mitarbeiter | daniel.fuchs@versicherung-demo.de |

## Abteilung 13 - Leistungsabrechnung (Queue QUEUE_AB_13)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| heike.bauer | Heike Bauer | Fuehrungskraft | heike.bauer@versicherung-demo.de |
| patrick.ziegler | Patrick Ziegler | Administrator | patrick.ziegler@versicherung-demo.de |
| verena.winkler | Verena Winkler | Mitarbeiter | verena.winkler@versicherung-demo.de |
| markus.scholz | Markus Scholz | Mitarbeiter | markus.scholz@versicherung-demo.de |
| anja.pohl | Anja Pohl | Mitarbeiter | anja.pohl@versicherung-demo.de |

## Abteilung 14 - Kundenservice (Queue QUEUE_AB_14)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| matthias.stein | Matthias Stein | Fuehrungskraft | matthias.stein@versicherung-demo.de |
| birgit.brandt | Birgit Brandt | Administrator | birgit.brandt@versicherung-demo.de |
| dirk.engel | Dirk Engel | Mitarbeiter | dirk.engel@versicherung-demo.de |
| jana.haas | Jana Haas | Mitarbeiter | jana.haas@versicherung-demo.de |
| thomas.schaefer | Thomas Schaefer | Mitarbeiter | thomas.schaefer@versicherung-demo.de |

## Abteilung 15 - Betrugspraevention (Queue QUEUE_AB_15)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| nicole.peters | Nicole Peters | Fuehrungskraft | nicole.peters@versicherung-demo.de |
| tobias.lorenz | Tobias Lorenz | Administrator | tobias.lorenz@versicherung-demo.de |
| martina.kraus | Martina Kraus | Mitarbeiter | martina.kraus@versicherung-demo.de |
| rainer.lange | Rainer Lange | Mitarbeiter | rainer.lange@versicherung-demo.de |
| melanie.graf | Melanie Graf | Mitarbeiter | melanie.graf@versicherung-demo.de |

## Abteilung 16 - Underwriting und Risikopruefung (Queue QUEUE_AB_16)

| Benutzername | Name | Rolle | E-Mail |
|---|---|---|---|
| stefan.sommer | Stefan Sommer | Fuehrungskraft | stefan.sommer@versicherung-demo.de |
| petra.franke | Petra Franke | Administrator | petra.franke@versicherung-demo.de |
| florian.huber | Florian Huber | Mitarbeiter | florian.huber@versicherung-demo.de |
| susanne.horn | Susanne Horn | Mitarbeiter | susanne.horn@versicherung-demo.de |
| holger.voigt | Holger Voigt | Mitarbeiter | holger.voigt@versicherung-demo.de |

