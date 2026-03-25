parser grammar HiveSqlParser;

options { tokenVocab = HiveSqlLexer; }

// ============================================================
//  Entry point
// ============================================================
program
    : statement ( SEMICOLON statement )* SEMICOLON? EOF
    ;

statement
    : selectStatement
    | insertStatement
    | createTableStatement
    | createViewStatement
    | dropStatement
    | alterStatement
    | useStatement
    | showStatement
    | describeStatement
    | explainStatement
    | setStatement
    | loadStatement
    | truncateStatement
    | mergeStatement
    ;

// ============================================================
//  SELECT
// ============================================================
selectStatement
    : withClause? queryExpression
    ;

withClause
    : KW_WITH namedQuery ( COMMA namedQuery )*
    ;

namedQuery
    : name=Identifier KW_AS LPAREN queryExpression RPAREN
    ;

queryExpression
    : queryTerm
      ( ( KW_UNION | KW_INTERSECT | KW_EXCEPT ) ( KW_ALL | KW_DISTINCT )? queryTerm )*
    ;

queryTerm
    : queryPrimary
    ;

queryPrimary
    : KW_SELECT setQuantifier? selectItems
      fromClause?
      whereClause?
      groupByClause?
      havingClause?
      windowClause?
      orderByClause?
      clusterByClause?
      distributeByClause?
      sortByClause?
      limitClause?
    | LPAREN queryExpression RPAREN
    ;

setQuantifier
    : KW_DISTINCT
    | KW_ALL
    ;

selectItems
    : selectItem ( COMMA selectItem )*
    ;

selectItem
    : expression ( KW_AS? alias=Identifier )?
    | tableOrAlias DOT STAR
    | STAR
    ;

// ============================================================
//  FROM and JOINs
// ============================================================
fromClause
    : KW_FROM tableReferences
    ;

tableReferences
    : tableReference ( COMMA tableReference )*
    ;

tableReference
    : tableSource joinPart*
    ;

tableSource
    : tableSourceItem ( KW_AS? alias=Identifier )?
    | LPAREN queryExpression RPAREN ( KW_AS? alias=Identifier )?
    | lateralView
    ;

tableSourceItem
    : tableName
    | LPAREN tableReference ( COMMA tableReference )* RPAREN
    ;

tableName
    : db=Identifier DOT tbl=Identifier
    | tbl=Identifier
    ;

lateralView
    : KW_LATERAL KW_VIEW ( KW_OUTER )?
      ( KW_EXPLODE | KW_POSEXPLODE | KW_JSON_TUPLE | KW_PARSE_URL_TUPLE | KW_INLINE | functionCall )
      LPAREN expression ( COMMA expression )* RPAREN
      KW_AS Identifier ( COMMA Identifier )*
    ;

joinPart
    : ( KW_INNER | KW_CROSS | KW_LEFT KW_OUTER? | KW_RIGHT KW_OUTER?
      | KW_FULL KW_OUTER? | KW_LEFT KW_SEMI | KW_LEFT KW_ANTI )
      KW_JOIN tableSource ( KW_ON expression | KW_USING LPAREN Identifier ( COMMA Identifier )* RPAREN )?
    | COMMA tableSource
    ;

// ============================================================
//  WHERE / GROUP BY / HAVING / ORDER BY / LIMIT
// ============================================================
whereClause
    : KW_WHERE expression
    ;

groupByClause
    : KW_GROUP KW_BY expression ( COMMA expression )*
      ( KW_WITH ( KW_CUBE | KW_ROLLUP ) | KW_GROUPING KW_SETS LPAREN groupingSet ( COMMA groupingSet )* RPAREN )?
    ;

groupingSet
    : LPAREN expression ( COMMA expression )* RPAREN
    | expression
    ;

havingClause
    : KW_HAVING expression
    ;

windowClause
    : KW_WINDOW Identifier KW_AS window ( COMMA Identifier KW_AS window )*
    ;

orderByClause
    : KW_ORDER KW_BY sortItem ( COMMA sortItem )*
    ;

sortByClause
    : KW_SORT KW_BY sortItem ( COMMA sortItem )*
    ;

distributeByClause
    : KW_DISTRIBUTE KW_BY expression ( COMMA expression )*
    ;

clusterByClause
    : KW_CLUSTER KW_BY expression ( COMMA expression )*
    ;

sortItem
    : expression ( KW_ASC | KW_DESC )? ( KW_NULLS ( KW_FIRST | KW_LAST ) )?
    ;

limitClause
    : KW_LIMIT ( KW_ALL | limit=expression ( COMMA offset=expression )? )
    ;

// ============================================================
//  INSERT
// ============================================================
insertStatement
    : KW_INSERT ( KW_INTO | KW_OVERWRITE ) ( KW_TABLE )? tableName
      partitionClause?
      ( selectStatement | KW_VALUES rowValues ( COMMA rowValues )* )
    ;

rowValues
    : LPAREN expression ( COMMA expression )* RPAREN
    ;

partitionClause
    : KW_PARTITION LPAREN partitionSpec ( COMMA partitionSpec )* RPAREN
    ;

partitionSpec
    : Identifier ( EQUAL expression )?
    ;

// ============================================================
//  CREATE TABLE
// ============================================================
createTableStatement
    : KW_CREATE ( KW_EXTERNAL )? KW_TABLE ( KW_IF KW_NOT KW_EXISTS )? tableName
      ( LPAREN columnDef ( COMMA columnDef )* RPAREN )?
      ( KW_COMMENT StringLiteral )?
      partitionedByClause?
      clusteredByClause?
      rowFormatClause?
      storedAsClause?
      ( KW_LOCATION StringLiteral )?
      tablePropertiesClause?
      ( KW_AS selectStatement )?
    | KW_CREATE KW_TABLE ( KW_IF KW_NOT KW_EXISTS )? tableName
      KW_LIKE tableName
    ;

columnDef
    : Identifier dataType ( KW_COMMENT StringLiteral )?
    ;

dataType
    : primitiveType
    | KW_ARRAY '<' dataType '>'
    | KW_MAP '<' primitiveType ',' dataType '>'
    | KW_STRUCT '<' structField ( ',' structField )* '>'
    | KW_UNIONTYPE '<' dataType ( ',' dataType )* '>'
    ;

primitiveType
    : KW_TINYINT | KW_SMALLINT | KW_INT | KW_INTEGER | KW_BIGINT
    | KW_FLOAT | KW_DOUBLE ( KW_PRECISION )?
    | KW_DECIMAL ( LPAREN IntegerLiteral ( COMMA IntegerLiteral )? RPAREN )?
    | KW_DATE | KW_TIMESTAMP
    | KW_STRING | KW_VARCHAR LPAREN IntegerLiteral RPAREN | KW_CHAR LPAREN IntegerLiteral RPAREN
    | KW_BOOLEAN
    | KW_BINARY
    ;

structField
    : Identifier ':' dataType ( KW_COMMENT StringLiteral )?
    ;

partitionedByClause
    : KW_PARTITIONED KW_BY LPAREN columnDef ( COMMA columnDef )* RPAREN
    ;

clusteredByClause
    : KW_CLUSTERED KW_BY LPAREN Identifier ( COMMA Identifier )* RPAREN
      ( KW_SORTED KW_BY LPAREN sortItem ( COMMA sortItem )* RPAREN )?
      KW_INTO IntegerLiteral KW_BUCKETS
    ;

rowFormatClause
    : KW_ROW KW_FORMAT ( KW_DELIMITED rowFormatDelimited | KW_SERDE StringLiteral ( KW_WITH KW_SERDEPROPERTIES tableProperties )? )
    ;

rowFormatDelimited
    : ( KW_FIELDS KW_TERMINATED KW_BY StringLiteral ( KW_ESCAPED KW_BY StringLiteral )? )?
      ( KW_COLLECTION KW_ITEMS KW_TERMINATED KW_BY StringLiteral )?
      ( KW_MAP KW_KEYS KW_TERMINATED KW_BY StringLiteral )?
      ( KW_LINES KW_TERMINATED KW_BY StringLiteral )?
      ( KW_NULL KW_DEFINED KW_AS StringLiteral )?
    ;

storedAsClause
    : KW_STORED KW_AS
      ( KW_TEXTFILE | KW_SEQUENCEFILE | KW_RCFILE | KW_ORC | KW_PARQUET | KW_AVRO | KW_JSONFILE
      | KW_INPUTFORMAT StringLiteral KW_OUTPUTFORMAT StringLiteral )
    ;

tablePropertiesClause
    : KW_TBLPROPERTIES tableProperties
    ;

tableProperties
    : LPAREN tableProperty ( COMMA tableProperty )* RPAREN
    ;

tableProperty
    : key=StringLiteral EQUAL value=StringLiteral
    ;

// ============================================================
//  CREATE VIEW
// ============================================================
createViewStatement
    : KW_CREATE ( KW_OR KW_REPLACE )? KW_VIEW ( KW_IF KW_NOT KW_EXISTS )? tableName
      ( LPAREN columnDef ( COMMA columnDef )* RPAREN )?
      ( KW_COMMENT StringLiteral )?
      tablePropertiesClause?
      KW_AS selectStatement
    ;

// ============================================================
//  DROP / ALTER / USE / SHOW / DESCRIBE / EXPLAIN / SET / LOAD / TRUNCATE / MERGE
// ============================================================
dropStatement
    : KW_DROP ( KW_TABLE | KW_VIEW | KW_DATABASE | KW_INDEX )
      ( KW_IF KW_EXISTS )? tableName
      ( KW_PURGE )?
    ;

alterStatement
    : KW_ALTER KW_TABLE tableName alterTableAction
    | KW_ALTER KW_VIEW tableName KW_AS selectStatement
    ;

alterTableAction
    : KW_ADD partitionClause+
    | KW_DROP ( KW_IF KW_EXISTS )? partitionClause
    | KW_RENAME KW_TO tableName
    | KW_SET tablePropertiesClause
    | KW_SET KW_SERDEPROPERTIES tableProperties
    | KW_CHANGE ( KW_COLUMN )? Identifier columnDef
    | KW_ADD KW_COLUMNS LPAREN columnDef ( COMMA columnDef )* RPAREN
    | KW_REPLACE KW_COLUMNS LPAREN columnDef ( COMMA columnDef )* RPAREN
    ;

useStatement     : KW_USE Identifier ;
showStatement    : KW_SHOW ( KW_TABLES | KW_DATABASES | KW_VIEWS | KW_FUNCTIONS | KW_PARTITIONS tableName ) ;
describeStatement: KW_DESCRIBE ( KW_EXTENDED | KW_FORMATTED )? tableName ;
explainStatement : KW_EXPLAIN ( KW_EXTENDED | KW_FORMATTED | KW_DEPENDENCY )? statement ;
setStatement     : KW_SET Identifier EQUAL expression ;
loadStatement    : KW_LOAD KW_DATA ( KW_LOCAL )? KW_INPATH StringLiteral ( KW_OVERWRITE )? KW_INTO KW_TABLE tableName partitionClause? ;
truncateStatement: KW_TRUNCATE KW_TABLE tableName partitionClause? ;

mergeStatement
    : KW_MERGE KW_INTO tableName ( KW_AS? Identifier )?
      KW_USING tableSource
      KW_ON expression
      mergeWhenClause+
    ;

mergeWhenClause
    : KW_WHEN KW_MATCHED ( KW_AND expression )? KW_THEN ( KW_UPDATE KW_SET setItem ( COMMA setItem )* | KW_DELETE )
    | KW_WHEN KW_NOT KW_MATCHED ( KW_AND expression )? KW_THEN KW_INSERT KW_VALUES rowValues
    ;

setItem : Identifier EQUAL expression ;

// ============================================================
//  Expressions
// ============================================================
expression
    : orExpression
    ;

orExpression
    : andExpression ( KW_OR andExpression )*
    ;

andExpression
    : notExpression ( KW_AND notExpression )*
    ;

notExpression
    : KW_NOT notExpression
    | comparisonExpression
    ;

comparisonExpression
    : addExpression
      ( ( EQUAL | NOTEQUAL | LESSTHAN | GREATERTHAN | LESSTHANOREQUALTO | GREATERTHANOREQUALTO
        | KW_LIKE | KW_RLIKE | KW_REGEXP
        | KW_IS KW_NOT? KW_NULL
        | KW_NOT? KW_IN LPAREN expression ( COMMA expression )* RPAREN
        | KW_NOT? KW_BETWEEN expression KW_AND expression
        | KW_NOT? KW_EXISTS LPAREN queryExpression RPAREN
        ) addExpression? )?
    ;

addExpression
    : multiplyExpression ( ( PLUS | MINUS | CONCAT ) multiplyExpression )*
    ;

multiplyExpression
    : unaryExpression ( ( STAR | DIVIDE | MOD | AMPERSAND | BITWISEOR | BITWISEXOR ) unaryExpression )*
    ;

unaryExpression
    : ( PLUS | MINUS | TILDE ) unaryExpression
    | primaryExpression
    ;

primaryExpression
    : literal
    | columnReference
    | functionCall
    | caseExpression
    | castExpression
    | LPAREN expression RPAREN
    | LPAREN queryExpression RPAREN
    | overExpression
    ;

columnReference
    : ( tableOrAlias DOT )? Identifier
    ;

tableOrAlias
    : db=Identifier ( DOT schema=Identifier )?
    ;

functionCall
    : Identifier LPAREN ( KW_DISTINCT? expression ( COMMA expression )* | STAR )? RPAREN
    ;

overExpression
    : functionCall KW_OVER window
    ;

window
    : LPAREN
      ( KW_PARTITION KW_BY expression ( COMMA expression )* )?
      ( KW_ORDER KW_BY sortItem ( COMMA sortItem )* )?
      windowFrame?
      RPAREN
    | Identifier
    ;

windowFrame
    : ( KW_ROWS | KW_RANGE )
      ( KW_BETWEEN frameBound KW_AND frameBound | frameBound )
    ;

frameBound
    : KW_UNBOUNDED ( KW_PRECEDING | KW_FOLLOWING )
    | IntegerLiteral ( KW_PRECEDING | KW_FOLLOWING )
    | KW_CURRENT KW_ROW
    ;

caseExpression
    : KW_CASE expression? ( KW_WHEN expression KW_THEN expression )+ ( KW_ELSE expression )? KW_END
    ;

castExpression
    : KW_CAST LPAREN expression KW_AS dataType RPAREN
    ;

literal
    : IntegerLiteral
    | BigintLiteral
    | SmallintLiteral
    | TinyintLiteral
    | DecimalLiteral
    | StringLiteral
    | KW_TRUE
    | KW_FALSE
    | KW_NULL
    ;

// ============================================================
//  Missing keyword fragments referenced above
// ============================================================
KW_ANTI     : A N T I ;
KW_BUCKETS  : B U C K E T S ;
KW_CHAR     : C H A R ;
KW_BINARY   : B I N A R Y ;
KW_JSONFILE : J S O N F I L E ;
KW_MATCHED  : M A T C H E D ;
KW_ORC      : O R C ;
KW_PARQUET  : P A R Q U E T ;
KW_AVRO     : A V R O ;
KW_PRECISION: P R E C I S I O N ;
KW_RCFILE   : R C F I L E ;
KW_REPLACE_KW : R E P L A C E ;
KW_SEQUENCEFILE : S E Q U E N C E F I L E ;
KW_TEXTFILE : T E X T F I L E ;
