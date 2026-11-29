export function mergePresence(current, event) {
  const index=current.findIndex(item=>item.studentId===event.studentId);
  return index<0?[event,...current]:current.map((item,i)=>i===index?{...item,...event}:item);
}
