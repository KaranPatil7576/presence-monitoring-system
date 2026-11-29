import {describe,expect,it} from 'vitest';
import {mergePresence} from './presence';

describe('mergePresence',()=>{
  it('adds a newly observed student',()=>{
    expect(mergePresence([], {studentId:'S1',status:'PRESENT'})).toEqual([{studentId:'S1',status:'PRESENT'}]);
  });
  it('updates the existing student without duplicating the row',()=>{
    const old=[{studentId:'S1',status:'PRESENT',rssi:-55}];
    expect(mergePresence(old,{studentId:'S1',status:'ABSENT'})).toEqual([{studentId:'S1',status:'ABSENT',rssi:-55}]);
  });
});
