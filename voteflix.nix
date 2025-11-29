{
  lib,
  jre,
  maven,
  makeWrapper,
}:
let
  fs          = lib.fileset;
  sourceFiles = fs.intersection (fs.gitTracked ./.) (fs.unions [ ./pom.xml ./common ./client ./server ]);
  pname       = "voteflix";
  version     = "0.3.4";
  clientJar   = "client-${version}.jar";
  commonJar   = "common-${version}.jar";
  serverJar   = "server-${version}.jar";
in
fs.trace sourceFiles

maven.buildMavenPackage {
  inherit pname version;
  src = fs.toSource {
    root = ./.;
    fileset = sourceFiles;
  };
  mvnHash = "sha256-SZ1FIhvkblMwvHNp3kxzENd2v4V41iK1qqXUIziUp2o=";
  mvnParameters = lib.escapeShellArgs [ "-DVERSION=${version}" ];
  nativeBuildInputs = [ jre maven makeWrapper ];
  installPhase = ''
    mkdir -p $out/bin $out/share/java
    install -Dm644 server/target/${serverJar} $out/share/java
    install -Dm644 client/target/${clientJar} $out/share/java
    makeWrapper ${jre}/bin/java $out/bin/${pname} --add-flags "-jar $out/share/java/${clientJar}"
    makeWrapper ${jre}/bin/java $out/bin/${pname}-server --add-flags "-jar $out/share/java/${serverJar}"
  '';
}
