parser grammar FlinkSqlParser;

options { tokenVocab = FlinkSqlLexer; }

program
    : statement ( SEMICOLON statement )* SEMICOLON? EOF
    ;

statement
    : selectStatement
    | insertStatement
    | createStatement
    | dropStatement
    | alterStatement
    | useStatement
    | showStatement
    | describeStatement
    | explainStatement
    | setStatement
    | executeStatement
    ;

// ============================================================
//  SELECT (Flink SQL with time semantics)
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
      limitClause?
      offsetClause?
    | LPAREN queryExpression RPAREN
    ;

setQuantifier   : KW_DISTINCT | KW_ALL ;

selectItems
    : STAR
    | selectItem ( COMMA selectItem )*
    ;

selectItem
    : expression ( KW_AS? alias=Identifier )?
    | Identifier DOT STAR
    ;

fromClause
    : KW_FROM tableReferences
    ;

tableReferences
    : tableReference ( COMMA tableReference )*
    ;

tableReference
    : tablePrimary joinPart*
    ;

tablePrimary
    : tableName ( KW_AS? alias=Identifier )?
    | LPAREN queryExpression RPAREN ( KW_AS? alias=Identifier )?
    | tableFunction
    | matchRecognize
    ;

tableName
    : ( catalog=Identifier DOT )? ( db=Identifier DOT )? tbl=Identifier
    ;

tableFunction
    : KW_LATERAL KW_TABLE LPAREN functionCall RPAREN ( KW_AS? Identifier ( LPAREN Identifier ( COMMA Identifier )* RPAREN )? )?
    | KW_UNNEST LPAREN expression RPAREN ( KW_AS? Identifier )?
    ;

joinPart
    : ( KW_INNER | KW_CROSS | KW_LEFT KW_OUTER? | KW_RIGHT KW_OUTER?
      | KW_FULL KW_OUTER? | KW_LEFT KW_SEMI | KW_LEFT KW_ANTI )
      KW_JOIN tablePrimary ( KW_ON expression | KW_USING LPAREN Identifier ( COMMA Identifier )* RPAREN )?
    | KW_NATURAL KW_JOIN tablePrimary
    | KW_COMMA tablePrimary
    | KW_CROSS KW_JOIN tablePrimary
    // Temporal joins (Flink-specific)
    | KW_LEFT? KW_JOIN tablePrimary KW_FOR KW_SYSTEM_TIME KW_AS KW_OF Identifier KW_ON expression
    ;

whereClause     : KW_WHERE expression ;
havingClause    : KW_HAVING expression ;
orderByClause   : KW_ORDER KW_BY sortItem ( COMMA sortItem )* ;
limitClause     : KW_LIMIT ( KW_ALL | expression ) ;
offsetClause    : KW_OFFSET expression ( KW_ROW | KW_ROWS )? ;
sortItem        : expression ( KW_ASC | KW_DESC )? ( KW_NULLS ( KW_FIRST | KW_LAST ) )? ;

groupByClause
    : KW_GROUP KW_BY ( groupByList | groupingSets )
    ;

groupByList    : expression ( COMMA expression )* ;
groupingSets   : KW_GROUPING KW_SETS LPAREN groupingSet ( COMMA groupingSet )* RPAREN ;
groupingSet    : LPAREN expression ( COMMA expression )* RPAREN | expression ;

// Flink windowing (GROUP BY window functions)
windowClause
    : KW_WINDOW namedWindow ( COMMA namedWindow )*
    ;

namedWindow     : Identifier KW_AS windowSpec ;

windowSpec
    : LPAREN windowRef? partitionClause? orderClause? windowFrame? RPAREN
    ;

windowRef       : Identifier ;
partitionClause : KW_PARTITION KW_BY expression ( COMMA expression )* ;
orderClause     : KW_ORDER KW_BY sortItem ( COMMA sortItem )* ;

windowFrame
    : ( KW_ROWS | KW_RANGE | KW_GROUPS )
      KW_BETWEEN frameBound KW_AND frameBound
    ;

frameBound
    : KW_UNBOUNDED ( KW_PRECEDING | KW_FOLLOWING )
    | expression ( KW_PRECEDING | KW_FOLLOWING )
    | KW_CURRENT KW_ROW
    ;

// ============================================================
//  Flink Time Window Functions (TUMBLE, HOP, CUMULATE, SESSION)
// ============================================================
tvfCall
    : KW_TUMBLE LPAREN KW_TABLE tableName COMMA KW_DESCRIPTOR LPAREN Identifier RPAREN COMMA intervalLiteral RPAREN
    | KW_HOP LPAREN KW_TABLE tableName COMMA KW_DESCRIPTOR LPAREN Identifier RPAREN COMMA intervalLiteral COMMA intervalLiteral RPAREN
    | KW_CUMULATE LPAREN KW_TABLE tableName COMMA KW_DESCRIPTOR LPAREN Identifier RPAREN COMMA intervalLiteral COMMA intervalLiteral RPAREN
    | KW_SESSION LPAREN KW_TABLE tableName COMMA KW_DESCRIPTOR LPAREN Identifier RPAREN COMMA intervalLiteral RPAREN
    ;

intervalLiteral
    : KW_INTERVAL expression intervalUnit
    ;

intervalUnit
    : KW_YEAR | KW_MONTH | KW_WEEK | KW_DAY | KW_HOUR | KW_MINUTE | KW_SECOND
    | KW_MILLISECOND | KW_MICROSECOND
    ;

// ============================================================
//  INSERT
// ============================================================
insertStatement
    : KW_INSERT ( KW_INTO | KW_OVERWRITE ) tableName
      ( KW_PARTITION LPAREN partitionSpec ( COMMA partitionSpec )* RPAREN )?
      ( selectStatement | KW_VALUES rowValues ( COMMA rowValues )* )
    ;

rowValues     : LPAREN expression ( COMMA expression )* RPAREN ;
partitionSpec : Identifier ( EQUAL expression )? ;

// ============================================================
//  CREATE (TABLE / VIEW / DATABASE / CATALOG / FUNCTION)
// ============================================================
createStatement
    : createTableStatement
    | createViewStatement
    | createDatabaseStatement
    | createCatalogStatement
    | createFunctionStatement
    ;

// Flink DDL with WITH clause for connectors
createTableStatement
    : KW_CREATE ( KW_TEMPORARY )? KW_TABLE ( KW_IF KW_NOT KW_EXISTS )? tableName
      LPAREN tableColumn ( COMMA tableColumn )* RPAREN
      ( KW_COMMENT StringLiteral )?
      partitionedByClause?
      withClauseOptions
      ( KW_LIKE tableName likeOption* )?
    ;

tableColumn
    : columnDef
    | metadataColumnDef
    | computedColumnDef
    | watermarkSpec
    | tableConstraint
    ;

columnDef
    : Identifier dataType ( KW_NOT KW_NULL )? ( KW_COMMENT StringLiteral )?
    ;

metadataColumnDef
    : Identifier dataType KW_METADATA ( KW_FROM StringLiteral )? ( KW_VIRTUAL )?
    ;

computedColumnDef
    : Identifier KW_AS expression ( KW_COMMENT StringLiteral )?
    ;

// Flink-specific: WATERMARK definition
watermarkSpec
    : KW_WATERMARK KW_FOR Identifier KW_AS expression
    ;

tableConstraint
    : ( KW_CONSTRAINT Identifier )? ( KW_PRIMARY KW_KEY LPAREN Identifier ( COMMA Identifier )* RPAREN ( KW_NOT KW_ENFORCED )? | KW_UNIQUE LPAREN Identifier ( COMMA Identifier )* RPAREN )
    ;

partitionedByClause
    : KW_PARTITIONED KW_BY LPAREN Identifier ( COMMA Identifier )* RPAREN
    ;

// WITH clause for Flink connectors (e.g., kafka, jdbc, filesystem)
withClauseOptions
    : KW_WITH LPAREN tableProperty ( COMMA tableProperty )* RPAREN
    ;

tableProperty
    : key=StringLiteral EQUAL value=StringLiteral
    ;

likeOption
    : ( KW_INCLUDING | KW_EXCLUDING ) ( KW_ALL | KW_CONSTRAINTS | KW_GENERATED | KW_OPTIONS | KW_PARTITIONS | KW_WATERMARKS )
    ;

createViewStatement
    : KW_CREATE ( KW_TEMPORARY )? KW_VIEW ( KW_IF KW_NOT KW_EXISTS )? tableName
      ( LPAREN Identifier ( COMMA Identifier )* RPAREN )?
      ( KW_COMMENT StringLiteral )?
      KW_AS selectStatement
    ;

createDatabaseStatement
    : KW_CREATE KW_DATABASE ( KW_IF KW_NOT KW_EXISTS )? Identifier
      ( KW_COMMENT StringLiteral )?
      ( KW_WITH LPAREN tableProperty ( COMMA tableProperty )* RPAREN )?
    ;

createCatalogStatement
    : KW_CREATE KW_CATALOG ( KW_IF KW_NOT KW_EXISTS )? Identifier
      withClauseOptions
    ;

createFunctionStatement
    : KW_CREATE ( KW_TEMPORARY | KW_TEMPORARY KW_SYSTEM )? KW_FUNCTION ( KW_IF KW_NOT KW_EXISTS )? Identifier
      KW_AS StringLiteral
      ( KW_LANGUAGE ( KW_JAVA | KW_SCALA | KW_PYTHON | KW_SQL ) )?
      ( KW_USING KW_JAR StringLiteral ( COMMA StringLiteral )* )?
    ;

// ============================================================
//  DROP / ALTER / USE / SHOW / DESCRIBE / EXPLAIN / SET
// ============================================================
dropStatement     : KW_DROP ( KW_TABLE | KW_VIEW | KW_DATABASE | KW_CATALOG | KW_FUNCTION ) ( KW_IF KW_EXISTS )? tableName ;
useStatement      : KW_USE ( KW_CATALOG )? Identifier ( DOT Identifier )? ;
showStatement     : KW_SHOW ( KW_TABLES | KW_VIEWS | KW_DATABASES | KW_CATALOGS | KW_FUNCTIONS | KW_COLUMNS KW_FROM tableName | KW_JARS | KW_MODULES ) ;
describeStatement : KW_DESCRIBE ( KW_EXTENDED )? tableName ;
explainStatement  : KW_EXPLAIN ( KW_PLAN KW_FOR | KW_ESTIMATED KW_COST | KW_JSON_EXECUTION_PLAN )? statement ;
setStatement      : KW_SET ( Identifier EQUAL expression )? ;
executeStatement  : KW_EXECUTE KW_STATEMENT KW_SET KW_BEGIN statement+ KW_END ;

alterStatement
    : KW_ALTER KW_TABLE tableName ( KW_RENAME KW_TO tableName | KW_SET withClauseOptions | KW_ADD tableColumn ( COMMA tableColumn )* | KW_MODIFY tableColumn ( COMMA tableColumn )* | KW_DROP Identifier )
    | KW_ALTER KW_VIEW tableName ( KW_RENAME KW_TO tableName | KW_AS selectStatement )
    | KW_ALTER KW_DATABASE Identifier KW_SET withClauseOptions
    | KW_ALTER KW_CATALOG Identifier KW_SET withClauseOptions
    ;

// ============================================================
//  MATCH_RECOGNIZE (CEP pattern matching)
// ============================================================
matchRecognize
    : tablePrimary KW_MATCH_RECOGNIZE LPAREN
      partitionClause?
      orderClause?
      ( KW_MEASURES measureColumn ( COMMA measureColumn )* )?
      ( KW_ONE KW_ROW KW_PER KW_MATCH | KW_ALL KW_ROWS KW_PER KW_MATCH )?
      ( KW_AFTER KW_MATCH skipClause )?
      KW_PATTERN LPAREN patternDef RPAREN
      ( KW_WITHIN intervalLiteral )?
      KW_DEFINE defineClause ( COMMA defineClause )*
      RPAREN ( KW_AS? Identifier )?
    ;

measureColumn   : expression KW_AS Identifier ;
skipClause      : KW_SKIP KW_TO ( KW_NEXT KW_ROW | KW_PAST KW_LAST KW_ROW | KW_FIRST Identifier | KW_LAST Identifier ) ;
patternDef      : patternTerm ( '|' patternTerm )* ;
patternTerm     : patternQuantifier+ ;
patternQuantifier : Identifier ( '*' | '+' | '?' | '{' IntegerLiteral ( COMMA IntegerLiteral? )? '}' )? ;
defineClause    : Identifier KW_AS expression ;

// ============================================================
//  Data Types
// ============================================================
dataType
    : KW_ARRAY '<' dataType '>'
    | KW_MULTISET '<' dataType '>'
    | KW_MAP '<' dataType ',' dataType '>'
    | KW_ROW '<' rowField ( COMMA rowField )* '>'
    | primitiveType
    ;

rowField        : Identifier dataType ( KW_NOT KW_NULL )? ( KW_COMMENT StringLiteral )? ;

primitiveType
    : KW_BOOLEAN
    | KW_TINYINT
    | KW_SMALLINT
    | KW_INT | KW_INTEGER
    | KW_BIGINT
    | KW_FLOAT
    | KW_DOUBLE
    | KW_DATE
    | KW_TIME ( LPAREN IntegerLiteral RPAREN )? ( KW_WITHOUT KW_TIME KW_ZONE | KW_WITH KW_LOCAL KW_TIME KW_ZONE )?
    | KW_TIMESTAMP ( LPAREN IntegerLiteral RPAREN )? ( KW_WITHOUT KW_TIME KW_ZONE | KW_WITH KW_TIME KW_ZONE | KW_WITH KW_LOCAL KW_TIME KW_ZONE )?
    | KW_TIMESTAMP_LTZ ( LPAREN IntegerLiteral RPAREN )?
    | ( KW_CHAR | KW_VARCHAR | KW_BINARY | KW_BYTES ) ( LPAREN IntegerLiteral RPAREN )?
    | KW_STRING
    | KW_DECIMAL ( LPAREN IntegerLiteral ( COMMA IntegerLiteral )? RPAREN )?
    ;

// ============================================================
//  Expressions
// ============================================================
expression        : booleanExpression ;

booleanExpression
    : booleanExpression KW_OR booleanExpression
    | booleanExpression KW_AND booleanExpression
    | KW_NOT booleanExpression
    | KW_EXISTS LPAREN queryExpression RPAREN
    | valueExpression predicate?
    ;

predicate
    : KW_NOT? KW_BETWEEN lower=valueExpression KW_AND upper=valueExpression
    | KW_NOT? KW_IN LPAREN expression ( COMMA expression )* RPAREN
    | KW_NOT? KW_IN LPAREN queryExpression RPAREN
    | KW_NOT? KW_LIKE pattern=valueExpression ( KW_ESCAPE escape=valueExpression )?
    | KW_IS KW_NOT? KW_NULL
    | KW_IS KW_NOT? ( KW_TRUE | KW_FALSE | KW_UNKNOWN )
    | KW_IS KW_NOT? KW_DISTINCT KW_FROM right=valueExpression
    ;

valueExpression
    : primaryExpression
    | MINUS valueExpression
    | TILDE valueExpression
    | valueExpression ( STAR | DIVIDE | MOD ) valueExpression
    | valueExpression ( PLUS | MINUS | CONCAT | AMPERSAND | PIPE | HAT ) valueExpression
    | valueExpression comparisonOp valueExpression
    ;

comparisonOp
    : EQUAL | NOTEQUAL | LESSTHAN | LESSTHANOREQUALTO | GREATERTHAN | GREATERTHANOREQUALTO
    ;

primaryExpression
    : literal
    | columnRef
    | functionCall
    | tvfCall
    | LPAREN expression RPAREN
    | LPAREN queryExpression RPAREN
    | caseExpression
    | castExpression
    | primaryExpression LSQUARE expression RSQUARE
    | primaryExpression DOT Identifier
    | primaryExpression KW_OVER windowSpec
    ;

columnRef
    : ( Identifier DOT )? Identifier
    | STAR
    | Identifier DOT STAR
    ;

functionCall
    : Identifier LPAREN ( KW_DISTINCT? ( STAR | expression ( COMMA expression )* ) )? RPAREN
      ( KW_FILTER LPAREN KW_WHERE expression RPAREN )?
    | KW_TRIM LPAREN ( KW_LEADING | KW_TRAILING | KW_BOTH )? expression KW_FROM expression RPAREN
    | KW_EXTRACT LPAREN intervalUnit KW_FROM expression RPAREN
    | KW_CURRENT_DATE | KW_CURRENT_TIME | KW_CURRENT_TIMESTAMP
    | KW_CURRENT_WATERMARK LPAREN Identifier RPAREN
    ;

caseExpression
    : KW_CASE expression? ( KW_WHEN expression KW_THEN expression )+ ( KW_ELSE expression )? KW_END
    ;

castExpression
    : KW_CAST LPAREN expression KW_AS dataType RPAREN
    | KW_TRY_CAST LPAREN expression KW_AS dataType RPAREN
    ;

literal
    : KW_NULL
    | KW_TRUE | KW_FALSE
    | IntegerLiteral
    | LongLiteral
    | DecimalLiteral
    | DoubleLiteral
    | StringLiteral
    | KW_DATE StringLiteral
    | KW_TIME StringLiteral
    | KW_TIMESTAMP StringLiteral
    | intervalLiteral
    ;

// Extra tokens referenced above
KW_DESCRIPTOR   : D E S C R I P T O R ;
KW_ESTIMATED    : E S T I M A T E D ;
KW_EXCLUDING    : E X C L U D I N G ;
KW_GENERATED    : G E N E R A T E D ;
KW_GROUPS       : G R O U P S ;
KW_HOP          : H O P ;
KW_INCLUDING    : I N C L U D I N G ;
KW_JAVA         : J A V A ;
KW_JSON_EXECUTION_PLAN : J S O N '_' E X E C U T I O N '_' P L A N ;
KW_MODULES      : M O D U L E S ;
KW_ONE          : O N E ;
KW_PAST         : P A S T ;
KW_PYTHON       : P Y T H O N ;
KW_SCALA        : S C A L A ;
KW_SKIP         : S K I P ;
KW_STATEMENT    : S T A T E M E N T ;
KW_SYSTEM_TIME  : S Y S T E M '_' T I M E ;
KW_TRY_CAST     : T R Y '_' C A S T ;
KW_WATERMARKS   : W A T E R M A R K S ;
KW_WITHOUT      : W I T H O U T ;
