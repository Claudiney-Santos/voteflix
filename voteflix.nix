{
  lib,
  jre,
  maven,
  makeWrapper,
}:
let
  fs = lib.fileset;
  sourceFiles = fs.intersection (fs.gitTracked ./.) (fs.union ./pom.xml ./src);
  version = "0.2.1";
in
fs.trace sourceFiles

maven.buildMavenPackage {
  pname = "voteflix";
  version = "${version}";
  src = fs.toSource {
    root = ./.;
    fileset = sourceFiles;
  };
  mvnHash = "sha256-jX6JX1O+W0+k7iEXDl+J0k7TrrS7XGAhqbslBeurbto=";
  nativeBuildInputs = [ jre maven makeWrapper ];
  installPhase = ''
    mkdir -p $out/bin $out/share/voteflix
    install -Dm644 "target/voteflix-${version}.jar" $out/share/voteflix
    makeWrapper ${jre}/bin/java $out/bin/voteflix --add-flags "-cp $out/share/voteflix/voteflix-${version}.jar org.utfpr.voteflix.App"
  '';
}
