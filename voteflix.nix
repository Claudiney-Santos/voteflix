{
  lib,
  jre,
  maven,
  makeWrapper,
}:
let
  fs          = lib.fileset;
  sourceFiles = fs.intersection (fs.gitTracked ./.) (fs.union ./pom.xml ./src);
  pname       = "voteflix";
  version     = "0.2.2";
  jarFile     = "${pname}-${version}.jar";
in
fs.trace sourceFiles

maven.buildMavenPackage {
  inherit pname version;
  src = fs.toSource {
    root = ./.;
    fileset = sourceFiles;
  };
  mvnHash = "sha256-sdY1eAap8cFkSZJK/AF34er7n93nsllaofqnqLfULxM=";
  nativeBuildInputs = [ jre maven makeWrapper ];
  installPhase = ''
    mkdir -p $out/bin $out/share/java
    install -Dm644 "target/${jarFile}" $out/share/java
    makeWrapper ${jre}/bin/java $out/bin/${pname} --add-flags "-jar $out/share/java/${jarFile}"
  '';
}
