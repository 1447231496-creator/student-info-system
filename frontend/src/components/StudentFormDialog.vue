<template>
  <el-dialog
    :visible.sync="dialogVisible"
    :title="dialogTitle"
    width="640px"
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <el-form
      ref="studentForm"
      :model="form"
      :rules="rules"
      label-width="78px"
      class="student-form"
    >
      <el-row :gutter="18">
        <el-col :xs="24" :sm="12">
          <el-form-item label="学号" prop="studentNo">
            <el-input
              v-model.trim="form.studentNo"
              placeholder="如 2026001"
              maxlength="20"
            />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model.trim="form.name" placeholder="请输入姓名" maxlength="50" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio label="男">男</el-radio>
              <el-radio label="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="年级" prop="grade">
            <el-select v-model="form.grade" placeholder="请选择年级" style="width: 100%">
              <el-option
                v-for="year in gradeOptions"
                :key="year"
                :label="`${year} 级`"
                :value="year"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="专业" prop="major">
            <el-select v-model="form.major" placeholder="请选择专业" style="width: 100%">
              <el-option
                v-for="major in majorOptions"
                :key="major"
                :label="major"
                :value="major"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
              <el-option
                v-for="status in statusOptions"
                :key="status"
                :label="status"
                :value="status"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model.trim="form.phone" placeholder="请输入手机号" maxlength="11" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model.trim="form.email" placeholder="请输入邮箱" maxlength="100" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              placeholder="选填，最多 200 个字符"
              resize="none"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template slot="footer">
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存修改' : '确认新增' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script>
import { createStudent, updateStudent } from '@/api/students';

const CURRENT_YEAR = new Date().getFullYear();

function emptyForm() {
  return {
    studentNo: '',
    name: '',
    gender: '',
    major: '',
    grade: CURRENT_YEAR,
    phone: '',
    email: '',
    status: '在读',
    remark: ''
  };
}

export default {
  name: 'StudentFormDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    student: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      submitting: false,
      form: emptyForm(),
      majorOptions: [
        '计算机科学与技术',
        '软件工程',
        '数据科学与大数据技术',
        '人工智能',
        '网络工程',
        '电子信息工程'
      ],
      gradeOptions: Array.from({ length: 7 }, (_, index) => CURRENT_YEAR - index),
      statusOptions: ['在读', '休学', '毕业'],
      rules: {
        studentNo: [
          { required: true, message: '请输入学号', trigger: 'blur' },
          {
            pattern: /^[A-Za-z0-9-]{4,20}$/,
            message: '学号应为 4-20 位字母、数字或短横线',
            trigger: 'blur'
          }
        ],
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { max: 50, message: '姓名不能超过 50 个字符', trigger: 'blur' }
        ],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
        major: [{ required: true, message: '请选择专业', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          {
            pattern: /^1[3-9]\d{9}$/,
            message: '手机号格式不正确',
            trigger: 'blur'
          }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
        ],
        remark: [{ max: 200, message: '备注不能超过 200 个字符', trigger: 'blur' }]
      }
    };
  },
  computed: {
    isEdit() {
      return Boolean(this.student && this.student.id);
    },
    dialogTitle() {
      return this.isEdit ? '编辑学生' : '新增学生';
    },
    dialogVisible: {
      get() {
        return this.visible;
      },
      set(value) {
        this.$emit('update:visible', value);
      }
    }
  },
  watch: {
    visible(value) {
      if (value) {
        this.prepareForm();
      }
    }
  },
  methods: {
    prepareForm() {
      this.submitting = false;
      if (this.student) {
        this.form = {
          studentNo: this.student.studentNo || '',
          name: this.student.name || '',
          gender: this.student.gender || '',
          major: this.student.major || '',
          grade: this.student.grade || CURRENT_YEAR,
          phone: this.student.phone || '',
          email: this.student.email || '',
          status: this.student.status || '在读',
          remark: this.student.remark || ''
        };
      } else {
        this.form = emptyForm();
      }
      this.$nextTick(() => {
        if (this.$refs.studentForm) {
          this.$refs.studentForm.clearValidate();
        }
      });
    },
    handleClosed() {
      this.submitting = false;
      if (this.$refs.studentForm) {
        this.$refs.studentForm.clearValidate();
      }
    },
    handleSubmit() {
      this.$refs.studentForm.validate((valid) => {
        if (!valid) {
          return;
        }
        this.submitForm();
      });
    },
    async submitForm() {
      this.submitting = true;
      const payload = {
        studentNo: this.form.studentNo.trim(),
        name: this.form.name.trim(),
        gender: this.form.gender,
        major: this.form.major,
        grade: this.form.grade,
        phone: this.form.phone.trim(),
        email: this.form.email.trim(),
        status: this.form.status,
        remark: this.form.remark ? this.form.remark.trim() : ''
      };

      try {
        const saved = this.isEdit
          ? await updateStudent(this.student.id, payload)
          : await createStudent(payload);
        this.$message.success(this.isEdit ? '学生信息已更新' : '学生已新增');
        this.$emit('saved', {
          mode: this.isEdit ? 'update' : 'create',
          student: saved
        });
        this.dialogVisible = false;
      } catch (error) {
        // The Axios interceptor already shows the server's error message.
      } finally {
        this.submitting = false;
      }
    }
  }
};
</script>

<style scoped>
.student-form {
  padding-top: 4px;
}

.student-form ::v-deep .el-form-item {
  margin-bottom: 18px;
}

.student-form ::v-deep .el-form-item__label {
  color: #475569;
  font-weight: 500;
}

.student-form ::v-deep .el-radio-group {
  line-height: 40px;
}
</style>
