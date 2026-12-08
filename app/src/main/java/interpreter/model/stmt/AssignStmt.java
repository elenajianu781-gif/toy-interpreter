package interpreter.model.stmt;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(
        String name,
        IExp expression
) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException{

        IDictionary<String, IValue> symTable =
                state.getSymTable();

        IHeap heap = state.getHeap();

        if(!symTable.isDefined(name)){
            throw new StatementException(
                    "Variable " + name + " is not defined"
            );
        }

        IValue value = expression.eval(symTable,heap);
        IValue oldValue = symTable.lookup(name);

        if(!value.getType().equals(oldValue.getType())){
            throw new StatementException("Type mismatch for variable " + name);
        }

        symTable.update(name,value);
        return Optional.empty();
    }
    @Override
    public String toString() {
        return name + " = " + expression;
    }

}
