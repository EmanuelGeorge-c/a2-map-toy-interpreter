package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.model.exp.Relop;

public class Examples {
    // int v; v=2; print(v)
    public static final IStmt EX1 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("v"))
            )
    );

    // int a; int b; a=2+3*5; b=a+1; print(b)
    public static final IStmt EX2 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ArithExp(
                                    ArithOp.ADD,
                                    new ValueExp(new IntValue(2)),
                                    new ArithExp(ArithOp.MUL, new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5)))
                            )),
                            new CompStmt(
                                    new AssignStmt("b", new ArithExp(
                                            ArithOp.ADD,
                                            new VarExp("a"),
                                            new ValueExp(new IntValue(1))
                                    )),
                                    new PrintStmt(new VarExp("b"))
                            )
                    )
            )
    );

    // bool a; int v; a=true; (if a then v=2 else v=3); print(v)
    public static final IStmt EX3 = new CompStmt(
            new VarDeclStmt("a", new BoolType()),
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(
                                    new IfStmt(
                                            new VarExp("a"),
                                            new AssignStmt("v", new ValueExp(new IntValue(2))),
                                            new AssignStmt("v", new ValueExp(new IntValue(3)))
                                    ),
                                    new PrintStmt(new VarExp("v"))
                            )
                    )
            )
    );

    //bool a; a=2; print(a);
    public static final IStmt EX4 = new CompStmt(
      new VarDeclStmt("a",new BoolType()),
      new  CompStmt(
              new AssignStmt("a", new ValueExp(new IntValue(2))),
              new PrintStmt(new VarExp("a"))
      )
    );

    // string varf; varf = "test.in"; openRFile(varf);
    // int varc; readFile(varf, varc); print(varc);
    // readFile(varf, varc); print(varc); closeRFile(varf);

    public static final IStmt EX5 = new CompStmt(
            new VarDeclStmt("varf", new StringType()),
            new CompStmt(
                    new AssignStmt("varf", new ValueExp(new StringValue("test.in"))),
                    new CompStmt(
                            new OpenRFileStmt(new VarExp("varf")),
                            new CompStmt(
                                    new VarDeclStmt("varc", new IntType()),
                                    new CompStmt(
                                            new ReadFileStmt(new VarExp("varf"), "varc"),
                                            new CompStmt(
                                                    new PrintStmt(new VarExp("varc")),
                                                    new CompStmt(
                                                            new ReadFileStmt(new VarExp("varf"), "varc"),
                                                            new CompStmt(
                                                                    new PrintStmt(new VarExp("varc")),
                                                                    new CloseRFileStmt(new VarExp("varf"))
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            )
    );

    // int a; int b; a = 2; b = 3;
    // if (a < b) then print(5) else print(10);
    public static final IStmt EX6 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new IntValue(2))),
                            new CompStmt(
                                    new AssignStmt("b", new ValueExp(new IntValue(3))),
                                    new IfStmt(
                                            new RelationalExp(Relop.LT, new VarExp("a"), new VarExp("b")),
                                            new PrintStmt(new ValueExp(new IntValue(5))),
                                            new PrintStmt(new ValueExp(new IntValue(10)))
                                    )
                            )
                    )
            )
    );

    //int a; int b; bool c; a=1; b=2; c=a!=b; print(c);
    public static final IStmt EX7 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new VarDeclStmt("c", new BoolType()),
                            new CompStmt(
                                    new AssignStmt("a", new ValueExp(new IntValue(1))),
                                    new CompStmt(
                                            new AssignStmt("b", new ValueExp(new IntValue(2))),
                                            new CompStmt(
                                                    new AssignStmt("c", new RelationalExp(Relop.NE, new VarExp("a"), new VarExp("b"))),
                                                    new PrintStmt(new VarExp("c"))
                                            )
                                    )
                            )
                    )
            )
    );

    // A4 - Ex6: Ref int v; new(v,20); Ref Ref int a; new(a,v); print(v); print(a)
    public static final IStmt EX8 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new PrintStmt(new VarExp("a"))
                                    )
                            )
                    )
            )
    );

    // A4 - Ex7: Ref int v; new(v,20); Ref Ref int a; new(a,v); print(rH(v)); print(rH(rH(a))+5)
    public static final IStmt EX9 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                            new PrintStmt(new ArithExp(
                                                    ArithOp.ADD,
                                                    new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                    new ValueExp(new IntValue(5))
                                            ))
                                    )
                            )
                    )
            )
    );

    // A4 - Ex8: Ref int v; new(v,20); print(rH(v)); wH(v,30); print(rH(v)+5)
    public static final IStmt EX10 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                            new CompStmt(
                                    new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                    new PrintStmt(new ArithExp(
                                            ArithOp.ADD,
                                            new ReadHeapExp(new VarExp("v")),
                                            new ValueExp(new IntValue(5))
                                    ))
                            )
                    )
            )
    );

    // A4 - Ex9: Ref int v; new(v,20); Ref Ref int a; new(a,v); new(v,30); print(rH(rH(a)))
    public static final IStmt EX11 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new NewStmt("v", new ValueExp(new IntValue(30))),
                                            new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a"))))
                                    )
                            )
                    )
            )
    );

    // A4 - Ex10: int v; v=4; (while (v > 0) (print(v); v=v-1)); print(v)
    public static final IStmt EX12 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", new ValueExp(new IntValue(4))),
                    new CompStmt(
                            new WhileStmt(
                                    new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new AssignStmt("v", new ArithExp(
                                                    ArithOp.SUB,
                                                    new VarExp("v"),
                                                    new ValueExp(new IntValue(1))
                                            ))
                                    )
                            ),
                            new PrintStmt(new VarExp("v"))
                    )
            )
    );

    public static final IStmt EX13 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new NewStmt("a", new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("a"))
            )
    );

    // A5-Ex11 : int v; Ref int a; v=10; new(a,22);
    // fork(wH(a,30); v=32; print(v); print(rH(a)));
    // print(v); print(rH(a))
    public static final IStmt EX14 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new VarDeclStmt("a", new RefType(new IntType())),
                    new CompStmt(
                            new AssignStmt("v", new ValueExp(new IntValue(10))),
                            new CompStmt(
                                    new NewStmt("a", new ValueExp(new IntValue(22))),
                                    new CompStmt(
                                            new ForkStmt(new CompStmt(
                                                    new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                                    new CompStmt(
                                                            new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                            new CompStmt(
                                                                    new PrintStmt(new VarExp("v")),
                                                                    new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                            )
                                                    )
                                            )),
                                            new CompStmt(
                                                    new PrintStmt(new VarExp("v")),
                                                    new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                            )
                                    )
                            )
                    )
            )
    );

    // int a; int b; a=1; b=1; fork(b=2; print(b)); print(a)
    public static final IStmt EX15 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new IntValue(1))),
                            new CompStmt(
                                    new AssignStmt("b", new ValueExp(new IntValue(1))),
                                    new CompStmt(
                                            new ForkStmt(new CompStmt(
                                                    new AssignStmt("b", new ValueExp(new IntValue(2))),
                                                    new PrintStmt(new VarExp("b"))
                                            )),
                                            new PrintStmt(new VarExp("a"))
                                    )
                            )
                    )
            )
    );

}