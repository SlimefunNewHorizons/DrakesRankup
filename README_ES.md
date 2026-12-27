[🇬🇧 **English**](README.md) · [🇪🇸 **Español**](README_ES.md)

<div align= center>

![DrakesRankup](banner.svg)

# ⛩️ DrakesRankup

**Sistema de progresión por rangos anime/shōnen, auras, poderes y sumidero económico de late-game para DrakesCraft.**

Paper 1.21.11 · Java 21 · LuckPerms · Essentials · Slimefun

</div>

---

## Qué hace

DrakesRankup es la escalera de progresión de DrakesCraft: **30 rangos en 3 divisiones** que se compran con dinero del juego. Funciona en Slimefun, OneBlock, SkyBlock y OneChunk; el Clásico queda excluido.

Regla de diseño: ningún rango da más que el primer VIP y ninguno permite volar.

---

## Características

- **Requisitos**: dinero en todos los rangos; desde el 6 también horas jugadas y monstruos derrotados (`playtime-hours` y `mob-kills` en `ranks.yml`).
- **Beneficios pequeños y permanentes**: algunos hogares, bóvedas y bloques de isla, un kit por división y bonos menores en oficios y habilidades.
- **Mantención**: los rangos 1 al 10, el 20 y el 30 son permanentes; los demás se renuevan cada 30 días o vuelven al último rango permanente.
- **Aura visual** con tres niveles: completa, reducida y apagada.

---

## Comandos

| Comando | Descripción |
|---|---|
| `/rankup` (`/ranks`, `/rangos`) | Abre el menú de rangos. |
| `/rankup max` | Sube todos los rangos posibles. |
| `/rankup kit` | Entrega el kit de la división, una sola vez. |
| `/rankup maintain` | Renueva el rango por 30 días. |
| `/rankup particles` | Cambia la intensidad del aura. |
| `/rankup setuplp` | Reescribe en LuckPerms los permisos de los grupos de rango *(admin)*. |
| `/transform` (`/ki`) | Menú de poderes. |
| `/angel` | Modo de staff *(permiso `drakesrankup.staff`)*. |

---

## Permisos

| Permiso | Para qué |
|---|---|
| `drakesrankup.staff` | Comandos de staff. |
| `drakesrankup.admin` | Gestión de rangos. |

---

## Build

\\\ash
mvn clean package
\\\

El artefacto sale en \	arget/DrakesRankup-v1.0.0.jar\. Autor: **JackStar6677-1**.

---

## 📄 License & Intellectual Property

Copyright © 2026 [**JackStar6677-1**](https://github.com/JackStar6677-1) · [**DrakesCraft Labs**](https://github.com/SlimefunNewHorizons). All Rights Reserved.

This software is **Source-Available** for public inspection and technical audit. Redistribution, commercial repackaging, or unauthorized derivative distribution without explicit written permission from the author is strictly prohibited.