{ stdenv, lib }:
let
  fs = lib.fileset;
  sourceFiles = fs.gitTracked ./.;
in

fs.trace sourceFiles

stdenv.mkDerivation {
  name = "Projeto Final de Sistemas Distribuídos";
  src = fs.toSource {
    root = ./.;
    fileset = sourceFiles;
  };
  nativeBuildInputs = [ jdk ant ];
  buildPhase = "ant";
}
