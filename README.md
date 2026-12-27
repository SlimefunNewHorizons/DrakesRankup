<!-- credits:start -->
> **Credits & license.** Port and maintenance by [JackStar6677-1](https://github.com/JackStar6677-1) and [DrakesCraft Labs](https://github.com/SlimefunNewHorizons). Original authors: DrakesCraft-Labs (plugin.yml). Upstream license: **All Rights Reserved (Source-Available)** (see [LICENSE](LICENSE)). Details: [docs/UPSTREAM_ATTRIBUTION.md](docs/UPSTREAM_ATTRIBUTION.md) · Policy: [Rights & Attribution](https://github.com/SlimefunNewHorizons/.github/blob/main/RIGHTS_AND_ATTRIBUTION.md). Independent community project, not affiliated with or endorsed by the original authors or the official Slimefun team.
>
> **Créditos y licencia.** Port y mantenimiento por [JackStar6677-1](https://github.com/JackStar6677-1) y [DrakesCraft Labs](https://github.com/SlimefunNewHorizons). Autores originales: DrakesCraft-Labs (plugin.yml). Licencia original: **All Rights Reserved (Source-Available)**. Detalle en [docs/UPSTREAM_ATTRIBUTION.md](docs/UPSTREAM_ATTRIBUTION.md).
<!-- credits:end -->

> **Branches / Ramas.** `main`: Paper/Purpur 1.21.11 (Java 21). `port-26x`: Paper/Purpur 26.x (production: Purpur 26.2, Java 25). If another section of this README says otherwise, this note prevails. / Si otra seccion de este README dice otra cosa, prevalece esta nota.

<div align="center">

  <img src="https://raw.githubusercontent.com/SlimefunNewHorizons/DrakesRankup/main/banner.svg" alt="DrakesRankup Banner" width="920" />

# ⚡ DrakesRankup — Drake Edition

**Modular Rank Progression, Dynamic Requirements Engine & Multi-Tier Rewards**

<p>
  <a href="https://github.com/SlimefunNewHorizons/DrakesRankup"><img src="https://img.shields.io/badge/GitHub-DrakesRankup-181717?style=for-the-badge&logo=github" alt="GitHub"/></a>
  <img src="https://img.shields.io/badge/Slimefun4-Drake_Edition-22C55E?style=for-the-badge&logo=curseforge&logoColor=white" alt="Slimefun4"/>
  <img src="https://img.shields.io/badge/Built%20against-Paper%201.21.11-38BDF8?style=for-the-badge&logo=minecraft&logoColor=white" alt="Built against Paper 1.21.11"/>
  <img src="https://img.shields.io/badge/Java%20build-21-F89820?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21 build"/>
</p>

[🇬🇧 **English**](README.md) · [🇪🇸 **Español**](README_ES.md)

</div>

> ### 🏰 Join the Official DrakesCraft Community!
> 
> * 🎮 **Server IP**: `mc.drakescraft.cl` *(Java 1.21+ · Bedrock on the same address and port 25565; direct link on the website)*
> * 💬 **Official Discord**: [discord.gg/drakescraft](https://discord.gg/rv3vtXZTk7) — *Check out `#general-english`!*
> * 🌐 **Website & Guides**: [web.drakescraft.cl](https://web.drakescraft.cl) — 🛒 **Store**: [web.drakescraft.cl/store](https://web.drakescraft.cl/store.html)
> 
> *Play with this addon alongside the large Slimefun add-on network (see the website for the current list) live on our technical survival network!*

---

## 📖 What is DrakesRankup?

DrakesRankup is the long-term progression ladder of DrakesCraft: **30 ranks in 3 divisions**, bought with in-game money. It works in the Slimefun, OneBlock, SkyBlock and OneChunk modes; Classic Survival is excluded.

Design rule: no rank may give more than the first VIP rank, and no rank grants flight.

---

## ⚙️ Key Features & Systems

* 🏆 **Requirements**: money for every rank, plus playtime and mob kills from rank 6 (`playtime-hours` and `mob-kills` in `ranks.yml`).
* 📋 **GUI**: `/rankup` (or `/ranks`) shows progress, requirements and perks. `/rankup max` buys every affordable rank.
* 🎁 **Small permanent perks**: a few homes, vaults and island blocks, one kit per division, and minor Jobs and skill bonuses.
* 🛡️ **Maintenance**: ranks 1-10, 20 and 30 are permanent; the rest are renewed every 30 days with `/rankup maintain` or fall back to the last permanent rank.
* 🔧 **Permissions**: `/rankup setuplp` rewrites the permissions of every rank group in LuckPerms from `ranks.yml` and keeps existing prefixes.

---

## 📋 Technical Compatibility

| Parameter | Requirement |
|---|---|
| **Built against** | Paper API **1.21.11** (`pom.xml`), `api-version: '1.21'`, Java **21** bytecode (`java.version`, CI) |
| **Runs on (verified)** | DrakesCraft production: Purpur **26.2**, Java **25** (the Java 21 jar loads there). Other 26.x builds: not tested by CI |
| **Server Software** | Paper / Purpur / Folia 1.21.x; 26.2 verified on DrakesCraft |
| **Required Core** | [Slimefun4-Drake](https://github.com/SlimefunNewHorizons/Slimefun4-Drake) |
| **Architecture** | 100% Server-Side (Vanilla Minecraft clients can join without installing client mods) |

---

## 📥 Installation

1. Download the latest release `.jar` from the [Releases](https://github.com/SlimefunNewHorizons/DrakesRankup/releases) tab or [Modrinth](https://modrinth.com/organization/drakescraft-labs).
2. Place the `.jar` into your server's `plugins/` directory alongside `Slimefun4-Drake.jar`.
3. Start or restart your server. Recipes and machines will appear automatically in the Slimefun guide (`/sf guide`).

---

## 🛠️ Building from Source

```bash
git clone https://github.com/SlimefunNewHorizons/DrakesRankup.git
cd DrakesRankup
mvn clean package -DskipTests
```

The compiled artifact will be located under `target/DrakesRankup.jar`.

---

<div align="center">

**Developed and Maintained by [DrakesCraft Labs](https://github.com/SlimefunNewHorizons)**  
Licensed under **MIT**.

</div>

---

## 📄 License & Upstream Attribution

This project is a sovereign fork maintained by [**JackStar6677-1**](https://github.com/JackStar6677-1) under [**DrakesCraft Labs**](https://github.com/SlimefunNewHorizons).

- **Original Project:** Created by the upstream authors and the open-source community ([Upstream Repository](https://github.com/Slimefun)).
- **DrakesCraft Optimizations:** Built for Paper/Purpur 1.21.11 (Java 21 bytecode; running on Purpur 26.2 / Java 25 in production), high concurrency, asynchronous safety, and exploit/duplication prevention.
- **License:** Distributed under the original **MIT** license terms. See the [LICENSE](LICENSE) file for complete details.
