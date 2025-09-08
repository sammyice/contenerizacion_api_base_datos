--Ejecutar primero
DROP DATABASE IF EXISTS "CalendarioLaboral" WITH (FORCE);
--Ejecutar segundo
CREATE DATABASE "CalendarioLaboral";

--Para las siguientes instrucciones, se debe cambiar la conexión
\c CalendarioLaboral

--Crear la tabla TIPO
CREATE TABLE Tipo(
	Id SERIAL PRIMARY KEY,
	Tipo VARCHAR(100) NOT NULL
	);

--Crear la tabla PAIS
CREATE TABLE Pais(
	Id SERIAL PRIMARY KEY,
	Nombre VARCHAR(100) NOT NULL
	);

--Crear la tabla TIPO FESTIVO
CREATE TABLE TipoFestivo(
	Id SERIAL PRIMARY KEY,
	Tipo VARCHAR(100) NOT NULL
	);

--Crear la tabla FESTIVO
CREATE TABLE Festivo(
	Id SERIAL PRIMARY KEY,
	IdPais INT NOT NULL,
	CONSTRAINT fkFestivo_Pais FOREIGN KEY (IdPais) REFERENCES Pais(Id),
	Nombre VARCHAR(100) NOT NULL,
	Dia INT NOT NULL,
	Mes INT NOT NULL,
	DiasPascua INT NOT NULL,
	IdTipo INT NOT NULL,
	CONSTRAINT fkFestivo_Tipo FOREIGN KEY (IdTipo) REFERENCES TipoFestivo(Id)
	);

--Crear la tabla CALENDARIO
CREATE TABLE Calendario(
	Id SERIAL PRIMARY KEY,
	Fecha DATE NOT NULL,
	IdTipo INT NOT NULL,
    CONSTRAINT fkCalendario_Tipo FOREIGN KEY (IdTipo) REFERENCES Tipo(Id),
    Descripcion VARCHAR(100) NULL,
	IdPais INT NOT NULL,
	CONSTRAINT fkCalendario_Pais FOREIGN KEY (IdPais) REFERENCES Pais(Id)
	);

-- Crear indice para TIPO
CREATE UNIQUE INDEX ixTipo
	ON Tipo(Tipo);
  
CREATE UNIQUE INDEX ixTipoFestivo
	ON TipoFestivo(Tipo);

/* Crear indice para CALENDARIO
	ordenado por FECHA */
CREATE UNIQUE INDEX ixCalendario
	ON Calendario(IdPais, Fecha);