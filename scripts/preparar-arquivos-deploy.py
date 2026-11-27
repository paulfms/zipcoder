#!/usr/bin/env python3
"""Prepara cópias locais mínimas para inspeção; não publica nem envia arquivos."""
from pathlib import Path
import shutil
import tempfile

ROOT = Path(__file__).resolve().parent.parent
DEST = Path(tempfile.mkdtemp(prefix="zipcoder-revisao-deploy-"))


def copy(source: Path, target: Path) -> None:
    if source.is_symlink() or not source.is_file():
        raise RuntimeError(f"Arquivo ausente ou link simbólico: {source}")
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, target)


def fixed_files(folder: str, files: list[str]) -> None:
    for filename in files:
        copy(ROOT / folder / filename, DEST / folder / filename)


def source_files(folder: str, directory: str, suffixes: tuple[str, ...]) -> None:
    base = ROOT / folder / directory
    for file in sorted(base.rglob("*")):
        if file.is_symlink():
            raise RuntimeError(f"Link simbólico não permitido: {file}")
        if file.is_file() and file.suffix in suffixes and file.name != "api-config.generated.ts":
            relative = file.relative_to(ROOT / folder)
            copy(file, DEST / folder / relative)


fixed_files("backend", ["Dockerfile", ".dockerignore", "pom.xml"])
source_files("backend", "src/main/java", (".java",))
source_files("backend", "src/main/resources", (".properties", ".sql"))
fixed_files("frontend", ["Dockerfile", ".dockerignore", ".vercelignore", "angular.json", "package.json",
                         "package-lock.json", "tsconfig.json", "tsconfig.app.json", "proxy.conf.json",
                         "proxy.docker.conf.json", "vercel.json",
                         "scripts/configure-api.cjs"])
source_files("frontend", "src", (".ts", ".html", ".css"))
print(f"Arquivos separados para revisão local: {DEST}")
print("Esta etapa não realiza upload. Execute uma varredura de segredos antes de publicar.")
