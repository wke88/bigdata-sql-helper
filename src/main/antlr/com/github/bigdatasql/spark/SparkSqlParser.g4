parser grammar SparkSqlParser;

options { tokenVocab = SparkSqlLexer; }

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
    | cacheStatement
    | analyzeStatement
    | mergeStatement
    | updateStatement
    | deleteStatement
    ;

// ============================================================
//  SELECT (with Spark extensions: PIVOT, UNPIVOT, LATERAL VIEW)
// ============================================================
selectStatement
    : withClause? queryExpression
    ;

withClause
    : KW_WITH namedQuery ( COMMA namedQuery )*
    ;

namedQuery
    : name=Identifier ( LPAREN columnList RPAREN )? KW_AS LPAREN queryExpression RPAREN
    ;

queryExpression
    : queryTerm
      ( ( KW_UNION | KW_INTERSECT | KW_EXCEPT ) ( KW_ALL | KW_DISTINCT )? queryTerm )*
    ;

queryTerm
    : queryPrimary
    ;

queryPrimary
    : KW_SELECT hint* setQuantifier? selectItems
      fromClause?
      lateralView*
      whereClause?
      aggregationClause?
      havingClause?
      windowClause?
      orderByClause?
      sortByClause?
      distributeByClause?
      clusterByClause?
      limitClause?
    | LPAREN queryExpression RPAREN
    ;

hint
    : HINT_START hintStatement+ HINT_END
    ;

hintStatement
    : Identifier ( LPAREN primaryExpression ( COMMA primaryExpression )* RPAREN )?
    ;

setQuantifier : KW_DISTINCT | KW_ALL ;

selectItems
    : STAR
    | selectItem ( COMMA selectItem )*
    ;

selectItem
    : expression ( KW_AS? alias=Identifier )?
    | Identifier DOT STAR
    ;

columnList
    : Identifier ( COMMA Identifier )*
    ;

fromClause
    : KW_FROM relation ( COMMA relation )* pivotClause? unpivotClause?
    ;

relation
    : relationPrimary joinPart*
    ;

joinPart
    : ( KW_CROSS | KW_INNER | KW_LEFT KW_OUTER? | KW_RIGHT KW_OUTER?
      | KW_FULL KW_OUTER? | KW_LEFT KW_SEMI | KW_LEFT KW_ANTI | KW_ANTI )
      KW_JOIN relation joinCriteria?
    | KW_NATURAL KW_JOIN relation
    | COMMA relation
    ;

joinCriteria
    : KW_ON expression
    | KW_USING LPAREN Identifier ( COMMA Identifier )* RPAREN
    ;

relationPrimary
    : tableName sample? ( KW_AS? alias=Identifier )?
    | LPAREN queryExpression RPAREN ( KW_AS? alias=Identifier )?
    | lateralView
    | LPAREN relation RPAREN
    ;

tableName
    : ( db=Identifier DOT )? tbl=Identifier ( KW_AT version=expression )?
    | Identifier DOT Identifier DOT Identifier
    ;

lateralView
    : KW_LATERAL KW_VIEW ( KW_OUTER )?
      functionCall KW_AS? Identifier ( COMMA Identifier )*
    ;

sample
    : KW_TABLESAMPLE LPAREN sampleClause RPAREN
    ;

sampleClause
    : DecimalLiteral KW_PERCENT
    | IntegerLiteral KW_ROWS
    | KW_BUCKET IntegerLiteral KW_OUT KW_OF IntegerLiteral ( KW_ON expression )?
    ;

pivotClause
    : KW_PIVOT LPAREN
        functionCall ( KW_AS? Identifier )?
        ( COMMA functionCall ( KW_AS? Identifier )? )*
      KW_FOR ( Identifier | LPAREN Identifier ( COMMA Identifier )* RPAREN )
      KW_IN LPAREN pivotValue ( COMMA pivotValue )* RPAREN
      RPAREN
    ;

pivotValue
    : expression ( KW_AS? Identifier )?
    ;

unpivotClause
    : KW_UNPIVOT ( KW_INCLUDE KW_NULLS | KW_EXCLUDE KW_NULLS )? LPAREN
        ( Identifier | LPAREN Identifier ( COMMA Identifier )* RPAREN )
        KW_FOR Identifier KW_IN LPAREN expression ( KW_AS Identifier )? ( COMMA expression ( KW_AS Identifier )? )* RPAREN
      RPAREN
    ;

whereClause       : KW_WHERE expression ;
aggregationClause : KW_GROUP KW_BY expression ( COMMA expression )* groupByClauseExtension? ;
groupByClauseExtension : KW_WITH KW_ROLLUP | KW_WITH KW_CUBE | KW_GROUPING KW_SETS LPAREN groupingSet ( COMMA groupingSet )* RPAREN ;
groupingSet       : LPAREN expression ( COMMA expression )* RPAREN | expression ;
havingClause      : KW_HAVING expression ;
windowClause      : KW_WINDOW namedWindow ( COMMA namedWindow )* ;
namedWindow       : Identifier KW_AS windowSpec ;
orderByClause     : KW_ORDER KW_BY sortItem ( COMMA sortItem )* ;
sortByClause      : KW_SORT KW_BY sortItem ( COMMA sortItem )* ;
distributeByClause: KW_DISTRIBUTE KW_BY expression ( COMMA expression )* ;
clusterByClause   : KW_CLUSTER KW_BY expression ( COMMA expression )* ;
limitClause       : KW_LIMIT ( KW_ALL | expression ) ;
sortItem          : expression ( KW_ASC | KW_DESC )? ( KW_NULLS ( KW_FIRST | KW_LAST ) )? ;

// ============================================================
//  INSERT
// ============================================================
insertStatement
    : KW_INSERT ( KW_INTO | KW_OVERWRITE ) ( KW_TABLE )? tableName
      ( KW_PARTITION LPAREN partitionSpec ( COMMA partitionSpec )* RPAREN )?
      ( LPAREN columnList RPAREN )?
      ( KW_IF KW_NOT KW_EXISTS )?
      ( selectStatement | KW_VALUES rowValues ( COMMA rowValues )* )
    ;

rowValues         : LPAREN expression ( COMMA expression )* RPAREN ;
partitionSpec     : Identifier ( EQUAL expression )? ;

// ============================================================
//  CREATE TABLE
// ============================================================
createTableStatement
    : KW_CREATE ( KW_OR KW_REPLACE )? ( KW_EXTERNAL )? KW_TABLE ( KW_IF KW_NOT KW_EXISTS )? tableName
      ( LPAREN createOrReplaceTableColType ( COMMA createOrReplaceTableColType )* RPAREN )?
      tableProvider?
      ( KW_USING Identifier )?
      ( KW_OPTIONS tablePropertyList )?
      ( KW_PARTITIONED KW_BY LPAREN partitionFieldList RPAREN )?
      bucketSpec?
      ( KW_LOCATION StringLiteral )?
      ( KW_COMMENT StringLiteral )?
      ( KW_TBLPROPERTIES tablePropertyList )?
      ( KW_AS selectStatement )?
    ;

createOrReplaceTableColType
    : Identifier dataType colDefinitionOption*
    ;

colDefinitionOption
    : KW_NOT KW_NULL
    | KW_DEFAULT expression
    | KW_COMMENT StringLiteral
    | KW_PRIMARY KW_KEY
    ;

tableProvider     : KW_USING Identifier ( DOT Identifier )* ;
partitionFieldList: partitionField ( COMMA partitionField )* ;
partitionField    : Identifier dataType? KW_COMMENT? StringLiteral? ;
bucketSpec        : KW_CLUSTERED KW_BY LPAREN Identifier ( COMMA Identifier )* RPAREN ( KW_SORTED KW_BY LPAREN sortItem ( COMMA sortItem )* RPAREN )? KW_INTO IntegerLiteral KW_BUCKETS ;

tablePropertyList : LPAREN tableProperty ( COMMA tableProperty )* RPAREN ;
tableProperty     : key=tablePropertyKey ( EQUAL value=tablePropertyValue )? ;
tablePropertyKey  : Identifier ( DOT Identifier )* | StringLiteral ;
tablePropertyValue: IntegerLiteral | DecimalLiteral | BooleanLiteral | StringLiteral ;

// ============================================================
//  Data Types
// ============================================================
dataType
    : complex=KW_ARRAY '<' dataType '>'
    | complex=KW_MAP '<' dataType ',' dataType '>'
    | complex=KW_STRUCT '<' structField ( COMMA structField )* '>'
    | KW_INTERVAL from=intervalUnit ( KW_TO to=intervalUnit )?
    | primitiveDataType
    ;

primitiveDataType
    : name=KW_BOOLEAN
    | name=KW_TINYINT  | name=KW_BYTE
    | name=KW_SMALLINT | name=KW_SHORT
    | name=KW_INT | name=KW_INTEGER
    | name=KW_BIGINT | name=KW_LONG
    | name=KW_FLOAT  | name=KW_REAL
    | name=KW_DOUBLE
    | name=KW_DATE
    | name=KW_TIMESTAMP
    | name=( KW_VARCHAR | KW_CHAR | KW_STRING | KW_BINARY )
      ( LPAREN IntegerLiteral ( COMMA IntegerLiteral )? RPAREN )?
    | name=KW_DECIMAL ( LPAREN IntegerLiteral ( COMMA IntegerLiteral )? RPAREN )?
    | name=KW_VOID
    ;

structField       : Identifier ':' dataType ( KW_COMMENT StringLiteral )? ;
intervalUnit      : KW_YEAR | KW_MONTH | KW_WEEK | KW_DAY | KW_HOUR | KW_MINUTE | KW_SECOND
                  | KW_MILLISECOND | KW_MICROSECOND | KW_NANOSECOND ;

// ============================================================
//  CREATE VIEW / DROP / ALTER / etc.
// ============================================================
createViewStatement
    : KW_CREATE ( KW_OR KW_REPLACE )? ( KW_GLOBAL? KW_TEMPORARY )? KW_VIEW ( KW_IF KW_NOT KW_EXISTS )? tableName
      ( LPAREN Identifier ( KW_COMMENT StringLiteral )? ( COMMA Identifier ( KW_COMMENT StringLiteral )? )* RPAREN )?
      ( KW_COMMENT StringLiteral )?
      ( KW_TBLPROPERTIES tablePropertyList )?
      KW_AS selectStatement
    ;

dropStatement     : KW_DROP ( KW_TABLE | KW_VIEW | KW_DATABASE | KW_FUNCTION ) ( KW_IF KW_EXISTS )? tableName ( KW_PURGE )? ;
useStatement      : KW_USE Identifier ( DOT Identifier )? ;
showStatement     : KW_SHOW ( KW_TABLES | KW_VIEWS | KW_DATABASES | KW_NAMESPACES | KW_FUNCTIONS | KW_COLUMNS KW_FROM tableName | KW_PARTITIONS tableName ) ;
describeStatement : KW_DESCRIBE ( KW_TABLE | KW_QUERY | KW_FUNCTION )? ( KW_EXTENDED | KW_FORMATTED )? tableName ;
explainStatement  : KW_EXPLAIN ( KW_EXTENDED | KW_CODEGEN | KW_COST | KW_FORMATTED )? statement ;
setStatement      : KW_SET ( Identifier EQUAL expression )? ;
cacheStatement    : KW_CACHE ( KW_LAZY )? KW_TABLE tableName ( KW_OPTIONS tablePropertyList )? ( KW_AS? selectStatement )? ;
analyzeStatement  : KW_ANALYZE KW_TABLE tableName ( KW_PARTITION LPAREN partitionSpec RPAREN )? KW_COMPUTE KW_STATISTICS ( Identifier )* ;
updateStatement   : KW_UPDATE tableName KW_AS? Identifier? KW_SET setItem ( COMMA setItem )* ( KW_WHERE expression )? ;
deleteStatement   : KW_DELETE KW_FROM tableName ( KW_WHERE expression )? ;

alterStatement
    : KW_ALTER KW_TABLE tableName ( KW_ADD | KW_DROP ) ( KW_IF KW_NOT KW_EXISTS )? ( KW_COLUMN | KW_COLUMNS ) LPAREN createOrReplaceTableColType ( COMMA createOrReplaceTableColType )* RPAREN
    | KW_ALTER KW_TABLE tableName KW_RENAME KW_TO tableName
    | KW_ALTER KW_VIEW tableName KW_AS selectStatement
    ;

mergeStatement
    : KW_MERGE KW_INTO tableName ( KW_AS? Identifier )?
      KW_USING tableSource
      KW_ON expression
      mergeWhenClause+
    ;

tableSource       : relation ;

mergeWhenClause
    : KW_WHEN KW_MATCHED ( KW_AND expression )? KW_THEN ( KW_UPDATE KW_SET setItem ( COMMA setItem )* | KW_DELETE )
    | KW_WHEN KW_NOT KW_MATCHED ( KW_BY KW_TARGET )? ( KW_AND expression )? KW_THEN KW_INSERT ( LPAREN columnList RPAREN )? KW_VALUES rowValues
    | KW_WHEN KW_NOT KW_MATCHED KW_BY KW_SOURCE ( KW_AND expression )? KW_THEN ( KW_UPDATE KW_SET setItem ( COMMA setItem )* | KW_DELETE )
    ;

setItem           : Identifier EQUAL expression ;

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
    | KW_NOT? ( KW_LIKE | KW_ILIKE | KW_RLIKE | KW_REGEXP ) pattern=valueExpression
    | KW_IS KW_NOT? KW_NULL
    | KW_IS KW_NOT? ( KW_TRUE | KW_FALSE | KW_UNKNOWN )
    | KW_IS KW_NOT? KW_DISTINCT KW_FROM right=valueExpression
    ;

valueExpression
    : primaryExpression
    | MINUS valueExpression
    | PLUS valueExpression
    | TILDE valueExpression
    | valueExpression ( STAR | DIVIDE | MOD | KW_DIV ) valueExpression
    | valueExpression ( PLUS | MINUS | CONCAT | AMPERSAND | PIPE | HAT ) valueExpression
    | valueExpression comparisonOperator valueExpression
    | valueExpression COLONCOLON dataType
    ;

comparisonOperator
    : EQUAL | NOTEQUAL | LESSTHAN | LESSTHANOREQUALTO | GREATERTHAN | GREATERTHANOREQUALTO | NSEQ
    ;

primaryExpression
    : literal
    | Identifier
    | Identifier DOT Identifier ( DOT Identifier )*
    | STAR
    | Identifier DOT STAR
    | functionCall
    | LPAREN expression RPAREN
    | LPAREN expression ( COMMA expression )+ RPAREN
    | LPAREN queryExpression RPAREN
    | caseExpression
    | castExpression
    | primaryExpression LSQUARE valueExpression RSQUARE
    | primaryExpression DOT Identifier
    | primaryExpression KW_OVER windowSpec
    | ARROW primaryExpression
    ;

functionCall
    : Identifier LPAREN ( KW_DISTINCT? ( STAR | expression ( COMMA expression )* ) )? RPAREN
      ( KW_FILTER LPAREN KW_WHERE expression RPAREN )?
    | KW_TRIM LPAREN ( KW_LEADING | KW_TRAILING | KW_BOTH )? expression KW_FROM expression RPAREN
    | KW_EXTRACT LPAREN intervalUnit KW_FROM expression RPAREN
    ;

windowSpec
    : KW_OVER window
    ;

window
    : Identifier
    | LPAREN Identifier? ( KW_PARTITION KW_BY expression ( COMMA expression )* )?
      ( KW_ORDER KW_BY sortItem ( COMMA sortItem )* )?
      windowFrame?
      RPAREN
    ;

windowFrame
    : ( KW_ROWS | KW_RANGE )
      ( KW_BETWEEN frameBound KW_AND frameBound | frameBound )
    ;

frameBound
    : KW_UNBOUNDED ( KW_PRECEDING | KW_FOLLOWING )
    | expression ( KW_PRECEDING | KW_FOLLOWING )
    | KW_CURRENT KW_ROW
    ;

caseExpression
    : KW_CASE expression? ( KW_WHEN expression KW_THEN expression )+ ( KW_ELSE expression )? KW_END
    ;

castExpression
    : ( KW_CAST | KW_TRY_CAST ) LPAREN expression KW_AS dataType RPAREN
    ;

literal
    : KW_NULL
    | KW_TRUE | KW_FALSE
    | IntegerLiteral
    | BigintLiteral
    | TinyintLiteral
    | SmallintLiteral
    | DoubleLiteral
    | DecimalLiteral
    | ExponentLiteral
    | StringLiteral
    | HexLiteral
    | KW_DATE StringLiteral
    | KW_TIMESTAMP StringLiteral
    | KW_INTERVAL ( IntegerLiteral | StringLiteral ) intervalUnit ( KW_TO intervalUnit )?
    ;

KW_BYTE     : B Y T E ;
KW_LONG     : L O N G ;
KW_REAL     : R E A L ;
KW_SHORT    : S H O R T ;
KW_TABLESAMPLE : T A B L E S A M P L E ;
KW_NATURAL  : N A T U R A L ;
KW_PRECISION : P R E C I S I O N ;
