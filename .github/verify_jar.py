import glob, hashlib, json, struct, zipfile

jars = [j for j in glob.glob("build/libs/*.jar") if not j.endswith("-sources.jar")]
assert len(jars) == 1, f"expected one mod JAR, found {jars}"
jar = jars[0]

with zipfile.ZipFile(jar) as archive:
    names = set(archive.namelist())
    meta = json.loads(archive.read("fabric.mod.json"))
    assert meta["depends"]["minecraft"] == "1.21.1", "wrong Minecraft target"
    assert meta["depends"]["java"] == ">=21", "wrong Java requirement"

    for cfg_name in meta["mixins"]:
        cfg = json.loads(archive.read(cfg_name))
        assert cfg.get("refmap") in names, "refmap missing"
        for side in ("mixins", "client", "server"):
            for mixin in cfg.get(side, []):
                class_path = f'{cfg["package"].replace(".", "/")}/{mixin}.class'
                assert class_path in names, f"missing mixin {side}: {mixin}"

    for entry in meta["entrypoints"]["main"]:
        assert entry.replace(".", "/") + ".class" in names, f"missing {entry}"

    for name in names:
        if name.endswith(".class"):
            major = struct.unpack(">H", archive.read(name)[6:8])[0]
            assert major <= 65, f"{name} is newer than Java 21"

digest = hashlib.sha256(open(jar, "rb").read()).hexdigest()
line = f"{digest}  {jar.split('/')[-1]}\\n"
open("build/libs/SHA256.txt", "w").write(line)
print("JAR checks passed\\n" + line)
